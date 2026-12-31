#!/usr/bin/env python3
"""マトリクス型PCL(docs/pcl/**/*.md)とJUnitテストの整合性を検査する。

検査内容:
  1. 表の各行のセル数がヘッダと一致すること
  2. マトリクスのセルが空欄か「◯」(U+25EF)のみであること
  3. 各列(Cxx)がIN行・OU行の両方に少なくとも1つの◯を持つこと
  4. 「2. 対応表」の列IDが表の列と一致すること
  5. すべてのテストメソッド(@Test/@ParameterizedTest/@Property)が、いずれかのPCLの対応表に記載されていること
  6. 対応表が、存在しないテストメソッドを参照していないこと

使い方: python3 scripts/check_pcl.py  (リポジトリのルートで実行。問題があれば終了コード1)
"""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
PCL_DIR = ROOT / 'docs' / 'pcl'
METHOD_DECLARATION = re.compile(
    r'^[ \t]*(?:(?:public|protected|private|static|final)\s+)*void\s+(\w+)\s*\(', re.M)
TEST_ANNOTATION = re.compile(r'@(?:Test|ParameterizedTest|Property)\b')
REFERENCE = re.compile(r'\b(\w+Test)#(\w+)')


def find_test_methods(source):
    """テストメソッド名を返す。直前のメソッド宣言から自身の宣言までの間に、テストを示すアノテーションがあるものを
    テストメソッドとする(@CsvSource等、複数行にわたるアノテーションを挟む場合にも対応する)。"""
    names = []
    previous_end = 0
    for m in METHOD_DECLARATION.finditer(source):
        if TEST_ANNOTATION.search(source, previous_end, m.start()):
            names.append(m.group(1))
        previous_end = m.end()
    return names


def cells(line):
    return [c.strip() for c in re.split(r'(?<!\\)\|', line.strip())[1:-1]]


def section(text, start, end):
    s = text.find(start)
    if s < 0:
        return ''
    e = text.find(end, s)
    return text[s:e if e >= 0 else len(text)]


def check_file(path):
    text = path.read_text(encoding='utf-8')
    issues = []
    header, rows = None, []
    for no, line in enumerate(text.splitlines(), 1):
        if line.startswith('| 区分'):
            header = cells(line)
            continue
        if header is None:
            continue
        if not line.startswith('|'):
            if rows:
                break
            continue
        row = cells(line)
        if set(''.join(row)) <= set(':- '):
            continue
        if len(row) != len(header):
            issues.append(f'L{no}: セル数 {len(row)}(ヘッダは {len(header)})')
        rows.append((no, row))
    if header is None:
        return ['マトリクスの表が見つからない'], 0
    columns = header[3:]
    for no, row in rows:
        for cell in row[3:]:
            if cell not in ('', '◯'):
                issues.append(f'L{no}: マトリクスのセルに想定外の記号 {cell!r}')
    for k, column in enumerate(columns):
        idx = 3 + k
        has_in = any(r[0] == 'IN' and len(r) > idx and r[idx] == '◯' for _, r in rows)
        has_ou = any(r[0] == 'OU' and len(r) > idx and r[idx] == '◯' for _, r in rows)
        if not (has_in and has_ou):
            issues.append(f'{column}: ◯が{"IN" if not has_in else ""}{"OU" if not has_ou else ""}にない')
    mapped = set(re.findall(r'^- (C\d+):', text, re.M))
    if set(columns) != mapped:
        issues.append(f'表と対応表の列IDが不一致: 表のみ={sorted(set(columns) - mapped)} 対応表のみ={sorted(mapped - set(columns))}')
    return issues, len(columns)


def main():
    pcl_files = sorted(p for p in PCL_DIR.rglob('*.md') if p.name != 'README.md')
    # モジュール(core/cli/web/mcp)ごとに照合する(ArchitectureTest等、同名のテストクラスが複数のモジュールにあるため)
    test_methods = {}
    for test in ROOT.glob('*/src/test/java/**/*Test.java'):
        module = test.relative_to(ROOT).parts[0]
        test_methods.setdefault(module, set()).update(
            f'{test.stem}#{name}' for name in find_test_methods(test.read_text(encoding='utf-8')))

    failed = False
    total_columns = 0
    referenced = {}
    for path in pcl_files:
        issues, n = check_file(path)
        total_columns += n
        module = path.relative_to(PCL_DIR).parts[0]
        text = path.read_text(encoding='utf-8')
        mapping = section(text, '## 2.', '## 3.')
        refs = {f'{c}#{m}' for c, m in REFERENCE.findall(mapping)}
        referenced.setdefault(module, set()).update(refs)
        for ref in sorted(refs - test_methods.get(module, set())):
            issues.append(f'対応表が存在しないテストを参照: {ref}')
        if issues:
            failed = True
            print(f'NG {path.relative_to(ROOT)}')
            for issue in issues:
                print(f'   - {issue}')

    missing = sorted(f'{module}: {m}' for module, methods in test_methods.items()
                     for m in methods - referenced.get(module, set()))
    if missing:
        failed = True
        print('NG いずれのPCLの対応表にも記載されていないテストメソッド:')
        for m in missing:
            print(f'   - {m}')

    count = sum(len(methods) for methods in test_methods.values())
    print(f'PCL {len(pcl_files)}ファイル・チェック項目{total_columns}件、テストメソッド{count}件: '
          + ('問題あり' if failed else '問題なし'))
    return 1 if failed else 0


if __name__ == '__main__':
    sys.exit(main())
