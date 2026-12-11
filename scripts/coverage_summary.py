#!/usr/bin/env python3
"""JaCoCoのXMLレポート(<module>/build/reports/jacoco/test/jacocoTestReport.xml)から、
モジュールごとのテストカバレッジをMarkdownの表として出力する。

使い方: ./gradlew build の後に python3 scripts/coverage_summary.py
       (CIではGitHub Actionsのジョブのサマリーに出力する)
"""
import pathlib
import sys
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
COUNTERS = [('LINE', '行'), ('BRANCH', '分岐'), ('INSTRUCTION', '命令'), ('METHOD', 'メソッド')]


def counters(report):
    # レポート直下のcounter要素が、モジュール全体の集計値
    root = ET.parse(report).getroot()
    return {c.get('type'): (int(c.get('covered')), int(c.get('missed'))) for c in root.findall('counter')}


def percent(covered, missed):
    total = covered + missed
    return f'{covered * 100 / total:.1f}% ({covered}/{total})' if total else '-'


def main():
    reports = sorted(ROOT.glob('*/build/reports/jacoco/test/jacocoTestReport.xml'))
    if not reports:
        print('JaCoCoのレポートが見つかりません。先に ./gradlew build を実行してください。', file=sys.stderr)
        return 1
    lines = ['## テストカバレッジ(JaCoCo)', '',
             '| モジュール | ' + ' | '.join(label for _, label in COUNTERS) + ' |',
             '|---|' + '---:|' * len(COUNTERS)]
    totals = {key: [0, 0] for key, _ in COUNTERS}
    for report in reports:
        module = report.relative_to(ROOT).parts[0]
        c = counters(report)
        cols = []
        for key, _ in COUNTERS:
            covered, missed = c.get(key, (0, 0))
            totals[key][0] += covered
            totals[key][1] += missed
            cols.append(percent(covered, missed))
        lines.append(f'| {module} | ' + ' | '.join(cols) + ' |')
    lines.append('| **合計** | ' + ' | '.join(f'**{percent(*totals[key])}**' for key, _ in COUNTERS) + ' |')
    print('\n'.join(lines))
    return 0


if __name__ == '__main__':
    sys.exit(main())
