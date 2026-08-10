# pnamegen-cli

日本語論理名を物理名に変換するコマンドラインツールです。

## ビルドと実行

```sh
./gradlew :cli:bootJar
java -jar cli/build/libs/cli-<version>.jar [オプション] [入力ファイル...]
```

## 使い方

```
Usage: pnamegen [-hV] [--case=<caseToken>] [--delimiter=<delimiter>]
                [--output=<outputFile>] [--dictionary=<dictionaryFiles>]...
                [<inputFiles>...]
日本語論理名を物理名(DB物理名/プログラム識別子)に変換します。
      [<inputFiles>...]    入力ファイル(省略時は標準入力から読み込む)
      --case=<caseToken>   出力ケーススタイル: camelCase, CamelCase,
                              snake_case, SNAKE_CASE, kebab-case, KEBAB-CASE
                              (省略時は既定値を使用)
      --delimiter=<delimiter>
                            入出力の区切り文字(省略時はタブ文字)
      --dictionary=<dictionaryFiles>
                            辞書ファイル(.properties/.csv/.tsv)。複数回指定可
  -h, --help                Show this help message and exit.
      --output=<outputFile>
                            出力先ファイル(省略時は標準出力)
  -V, --version             Print version information and exit.
```

## 実行例

```sh
# 標準入力から読み込み、辞書1件を使ってcamelCaseで変換
echo "顧客名" | java -jar cli.jar --dictionary basic.properties --case camelCase

# 複数の入力ファイル・複数の辞書ファイルを指定し、結果をファイルに出力
java -jar cli.jar --dictionary basic.properties --dictionary extra.csv \
    --case snake_case --output result.tsv input1.txt input2.txt
```

## 既定のケーススタイルの変更

`--case`を省略した場合の既定値は、`application.yml`の`pnamegen.cli.default-case-style`で変更できます(初期値: `camelCase`)。

## 注意事項

- 辞書ファイルを1つも指定しない場合、すべての日本語はローマ字フォールバックで変換され、辞書による英訳は行われません。
- Spring Bootの起動ログはすべて標準エラー出力に出るため、標準出力にはパイプ/リダイレクト可能な変換結果のみが出力されます。
