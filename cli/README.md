# pnamegen-cli

日本語論理名を物理名に変換するコマンドラインツールです。

## ビルドと実行

```sh
./gradlew :cli:bootJar
java -jar cli/build/libs/cli.jar [オプション] [入力ファイル...]
```

## 使い方

```
Usage: pnamegen [-hV] [--show-unregistered] [--case=<caseToken>]
                [--delimiter=<delimiter>] [--output=<outputFile>]
                [--dictionary=<dictionaryFile>[,<dictionaryFile>...]]...
                [<inputFiles>...]
日本語論理名を物理名(DB物理名/プログラム識別子)に変換します。
      [<inputFiles>...]     入力ファイル(省略時は標準入力から読み込む)
      --case=<caseToken>    出力ケーススタイル: camelCase, CamelCase,
                              snake_case, SNAKE_CASE, kebab-case, KEBAB-CASE(既
                              定値: camelCase)
      --delimiter=<delimiter>
                            入出力の区切り文字(省略時はタブ文字)
      --dictionary=<dictionaryFile>[,<dictionaryFile>...]
                            辞書ファイル(.properties/.csv/.tsv)。複数回指定また
                              はカンマ区切りで複数指定可(先に指定したものほど優
                              先)
  -h, --help                Show this help message and exit.
      --output=<outputFile> 出力先ファイル(省略時は標準出力)
      --show-unregistered   辞書に登録されていない語(ローマ字で変換した日本語)を
                              3列目に出力する(複数ある場合は空白区切り)
  -V, --version             Print version information and exit.
```

## 実行例

```sh
# 標準入力から読み込み、辞書1件を使ってcamelCaseで変換
echo "顧客名" | java -jar cli.jar --dictionary basic.properties --case camelCase

# 複数の入力ファイル・複数の辞書ファイルを指定し、結果をファイルに出力
java -jar cli.jar --dictionary basic.properties --dictionary extra.csv \
    --case snake_case --output result.tsv input1.txt input2.txt

# 複数の辞書ファイルはカンマ区切りでも指定できる
java -jar cli.jar --dictionary=basic.properties,extra.csv input.txt
```

## 辞書に登録されていない語の確認

`--show-unregistered`を指定すると、辞書に登録されていない語(ローマ字で変換した日本語)を3列目に出力します。複数ある場合は空白で区切ります。

```sh
printf '顧客名\n解約予定日\n配送希望時間帯\n' | java -jar cli.jar --case snake_case --show-unregistered \
    --dictionary dictionary/sales.properties,dictionary/common.properties
```

```
顧客名	customer_name	
解約予定日	kaiyaku_scheduled_date	解約
配送希望時間帯	delivery_requested_time_obi	帯
```

- 3列目が空でない行について訳語を決めて辞書に追加し、再度変換する、という手順で辞書を整備できます(AIエージェントに訳語の候補を挙げさせる場合も同様です)。
- 未登録語がない行・空行も、3列目を空として出力します(列数は常に3)。
- 語の分け方は推定のため、3列目の語をそのまま見出し語にするとは限りません。上の例の`帯`は、`時間帯`として登録するのが適切です。
- 3列目が空でも、訳が適切とは限りません(辞書の語に分かれた結果、不自然な連結になる場合は検出できません)。

## 辞書ファイルの指定

`--dictionary`は、複数回の指定とカンマ区切りの指定のどちらも受け付けます。先に指定した辞書ほど優先されます。
各パスの前後の空白は除き、空の要素は無視します。指定方法はweb([`web/README.md`](../web/README.md))と共通です。

`--dictionary`を省略した場合の既定値は、次の順に解決されます(`--dictionary`を指定した場合は、既定値は使われません)。

1. システムプロパティ`pnamegen.dictionary`
2. 環境変数`PNAMEGEN_DICTIONARY`
3. 辞書なし(すべての日本語をローマ字で変換)

```sh
java -Dpnamegen.dictionary=basic.properties,extra.csv -jar cli.jar input.txt
PNAMEGEN_DICTIONARY=basic.properties,extra.csv java -jar cli.jar input.txt
```

## 既定のケーススタイルの変更

`--case`を省略した場合の既定値は、次の順に解決されます。

1. システムプロパティ`pnamegen.cli.default-case-style`
2. 環境変数`PNAMEGEN_CLI_DEFAULT_CASE_STYLE`
3. `camelCase`

```sh
java -Dpnamegen.cli.default-case-style=snake_case -jar cli.jar input.txt
PNAMEGEN_CLI_DEFAULT_CASE_STYLE=snake_case java -jar cli.jar input.txt
```

## 注意事項

- 入力の空行は、区切り文字のみの行として出力します(入力と出力の行を1対1に対応させるため)。
- 入力(入力ファイル・標準入力)はUTF-8として読み込みます。先頭のBOMは読み飛ばします。UTF-8として解釈できないバイト列を含む場合(Shift_JISで保存したファイル等)は、入力元と行番号を示すエラーメッセージを出力し、終了コード1で終了します(文字化けしたまま変換することはしません)。
- 入力の改行はLF・CRLF・CRのいずれも受け付けます。出力の改行は、OSに関わらずLFです。
- 辞書ファイルを1つも指定しない場合、すべての日本語はローマ字フォールバックで変換され、辞書による英訳は行われません。
- エラーメッセージやログはすべて標準エラー出力に出るため、標準出力にはパイプ/リダイレクト可能な変換結果のみが出力されます。
- 引数の誤り・入出力エラー等が発生した場合は、原因を含むエラーメッセージを1行出力し、終了コード1で終了します。スタックトレースは通常表示しません。調査のために表示する場合は`-Dorg.slf4j.simpleLogger.defaultLogLevel=debug`を指定してください。
- `-V`/`--version`で、バージョン(例: `pnamegen 0.0.0`)を表示します。バージョンはルートの`gradle.properties`の`version`で定義します。
- Springには依存せず、picocliのみで動作します(実行可能jarの形式にのみSpring Bootのビルドプラグインを用いています)。
