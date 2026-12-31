# PCL: ConvertCommand

- 対象クラス: `cli/src/main/java/cherry/pnamegen/cli/ConvertCommand.java`、`cli/src/main/java/cherry/pnamegen/cli/VersionProvider.java`(関連: `cli/src/main/java/cherry/pnamegen/cli/PnamegenCliApplication.java`、`cli/src/main/java/cherry/pnamegen/cli/CliArguments.java`、`cli/src/main/resources/cherry/pnamegen/cli/version.properties`、`gradle.properties`)
- テストクラス: `cli/src/test/java/cherry/pnamegen/cli/ConvertCommandTest.java`、`cli/src/test/java/cherry/pnamegen/cli/CliProcessTest.java`(CLIを別プロセスとして起動する結合テストを含む)
- モード: JUNIT_TO_MATRIX(C01〜C12)、DIFF_SYNC(C13〜C21を追加)、DIFF_SYNC(C22〜C33を追加)、DIFF_SYNC(C34〜C36を追加)、DIFF_SYNC(要確認事項の解消。列の追加なし)、DIFF_SYNC(C37・C38を追加)、DIFF_SYNC(C39〜C47を追加)、DIFF_SYNC(C48を追加)
- 概要: picocliのコマンドとしてオプション/位置引数を受け取り、検証して`CliArguments`を組み立て、`PhysicalNameConverter`を生成して`LineConverter`に変換を委譲する。想定内のエラー(引数・入出力・変換・入力の文字コード)は原因の連鎖を含む1行のメッセージを標準エラー出力に出し、終了コード1を返す。`--dictionary`は複数回の指定とカンマ区切りの指定のどちらも受け付け(先に指定したものほど優先。各パスの前後の空白は除き、空の要素は無視する)、省略時の既定値をシステムプロパティ`pnamegen.dictionary`、環境変数`PNAMEGEN_DICTIONARY`の順に解決する(`--dictionary`を指定した場合は既定値を置き換える)。`--show-unregistered`を指定すると、辞書に登録されていない語を出力の3列目に追加する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 | C35 | C36 | C37 | C38 | C39 | C40 | C41 | C42 | C43 | C44 | C45 | C46 | C47 | C48 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出し方法]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ picocli `CommandLine#execute(引数)` で実行 | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |
| IN | IN-1.2 | └ picocli `CommandLine#getUsageMessage()` でヘルプ文字列を取得 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `ConvertCommand.describe(Throwable)` を直接呼び出し |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ `PnamegenCliApplication#main` 経由で実行(別プロセスとして起動し、System.exitで終了) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2 | **[--dictionary]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 未指定 |  | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  |
| IN | IN-2.2 | └ 存在する `.properties` ファイル1件(`顧客=customer`) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.3 | └ 存在しないファイル |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 存在するがサポート外の拡張子(`.txt`) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ `.csv` / `.tsv` ファイル |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 複数回指定(指定順に辞書を連結) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ `.csv` ファイル1件のみ(`顧客,customer`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ `.tsv` ファイル1件のみ(`顧客<TAB>customer`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ Shift_JISで保存した `.csv` ファイル1件(`顧客,customer`、UTF-8として解釈できないバイト列を含む) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ カンマ区切りで2件を1回で指定(`--dictionary=<first.properties>,<second.csv>`。先の辞書に`顧客=client`、後の辞書に`顧客,customer`・`名,name`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 前後に空白のあるパスと空の要素を含む指定(`--dictionary " <パス> , ,"` と `--dictionary=`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ `顧客`・`名`を定義した `.properties` ファイル1件を指定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-3 | **[入力ファイル(位置引数)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 存在するファイル1件 | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |
| IN | IN-3.2 | └ 存在しないファイル |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 未指定(標準入力から読込む指定) |  |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3.4 | └ 複数ファイル指定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[--case]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 有効なトークン(`camelCase`)を指定 | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 不正なトークン(`not-a-case` / `bogus`)を指定 |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 省略 |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.4 | └ 有効なトークン(`CamelCase`)を指定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[--case省略時の既定値の解決元]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ システムプロパティ `pnamegen.cli.default-case-style=SNAKE_CASE` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ システムプロパティ・環境変数とも未設定(→ `camelCase`) |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-5.3 | └ 環境変数 `PNAMEGEN_CLI_DEFAULT_CASE_STYLE` のみ設定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.4 | └ システムプロパティと環境変数の両方を設定(システムプロパティ優先) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.5 | └ 既定値に不正なトークンを設定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.6 | └ 環境変数を設定し、`--case`も指定(`--case`優先) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6 | **[--output]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 書き込み可能なファイルパス | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |
| IN | IN-6.2 | └ 既存ディレクトリ(書き込み不可) |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.3 | └ 未指定(標準出力) |  |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-7 | **[--delimiter]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-7.1 | └ 未指定(既定値: タブ) | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-7.2 | └ 明示指定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8 | **[入力内容(入力ファイル / 標準入力)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.1 | └ 辞書登録語 `顧客` の1行 | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.2 | └ 辞書未登録語 `検索機能` の1行(ローマ字フォールバック) |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.3 | └ 辞書(CSV `顧客,customer` / TSV `名<TAB>name`)の組合せで変換する `顧客名` の1行 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.4 | └ 2ファイルに分けた `検索`(in1)・`機能`(in2)の各1行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.5 | └ 標準入力に `顧客名`・`検索機能` の2行(辞書なし) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.6 | └ 同一見出し語 `顧客` を、先の辞書で `client`・後の辞書で `customer` と定義 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.7 | └ 標準入力に先頭BOM(U+FEFF)付きの `検索` 1行(UTF-8) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.8 | └ 標準入力にShift_JISの `顧客名`・`検索` 2行(1行目からUTF-8として不正なバイト列) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.9 | └ 入力ファイルにUTF-8として不正なバイト列 / 先頭BOM |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.10 | └ `顧客名` の1行(入力ファイル / 標準入力) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-8.11 | └ `顧客検索`・`顧客` の2行(辞書は`顧客=customer`のみ) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-9 | **[describeに渡す例外]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-9.1 | └ メッセージありの `PhysicalNameConversionException`、原因はパスのみをメッセージに持つ `AccessDeniedException` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-9.2 | └ メッセージなし・原因なしの `IOException` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-9.3 | └ メッセージが空の `IllegalArgumentException` / `PhysicalNameConversionException` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-9.4 | └ 原因の連鎖が10段超、または循環参照 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-9.5 | └ 原因の連鎖が15段(`IOException` のメッセージ `e0`→`e1`→…→`e15`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-9.6 | └ 循環参照(`IOException` A・Bを相互に `initCause`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10 | **[その他の実行条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10.1 | └ 変換処理で `PhysicalNameConversionException` が発生(辞書ファイルの読込失敗等) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10.2 | └ `-h` / `-V` を指定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10.3 | └ 想定外の実行時例外が発生 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10.4 | └ `--help` のみを指定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-10.5 | └ JVMオプション `-Dorg.slf4j.simpleLogger.defaultLogLevel=debug` を指定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10.6 | └ `-V` のみを指定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10.7 | └ `--version` のみを指定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10.8 | └ `--show-unregistered` を指定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-11 | **[--dictionary省略時の既定値の解決元]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-11.1 | └ システムプロパティ `pnamegen.dictionary` に存在する辞書ファイル(`顧客=customer`・`名=name`)を設定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-11.2 | └ システムプロパティ `pnamegen.dictionary` に存在しないファイルを設定し、`--dictionary`も指定(`--dictionary`で置き換え) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-11.3 | └ 環境変数 `PNAMEGEN_DICTIONARY` のみ設定(カンマ区切り2件。先の辞書に`顧客=client`、後の辞書に`顧客,customer`・`名,name`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-11.4 | └ 環境変数 `PNAMEGEN_DICTIONARY` に存在しないファイルを設定し、`--dictionary`も指定(`--dictionary`優先) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-11.5 | └ 環境変数 `PNAMEGEN_DICTIONARY` に存在しないファイル、システムプロパティ `pnamegen.dictionary` に存在する辞書ファイルを設定(システムプロパティ優先) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-11.6 | └ 環境変数 `PNAMEGEN_DICTIONARY` を空文字列に設定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-11.7 | └ システムプロパティ・環境変数とも未設定(→ 辞書なし) |  | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[終了コード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 0(正常終了) | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 1(エラー終了) |  |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[変換結果の出力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 出力ファイルの内容が `顧客<TAB>customer` + 改行 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 出力ファイルの内容が `検索機能<TAB>kensakuKinou` + 改行 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 出力ファイルの内容が `検索機能<TAB>KENSAKU_KINOU` + 改行 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 変換結果が標準出力に出力され、標準出力にはそれ以外が出ない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-2.5 | └ 出力ファイルの内容が `顧客名<TAB>customerName` + 改行(CSV・TSVの両辞書が適用される) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 出力ファイルの内容が `顧客<TAB>client` + 改行(先に指定した辞書が優先) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ 出力ファイルの内容が `検索,kensaku` + 改行 + `機能,kinou` + 改行(入力ファイル順に連結、区切り文字`,`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ 標準出力が `顧客名<TAB>kokyakumei` + 改行 + `検索機能<TAB>kensakuKinou` + 改行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ 標準出力が `検索機能<TAB>kensaku_kinou` + 改行(環境変数の `snake_case`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ 標準出力が `検索機能<TAB>kensaku-kinou` + 改行(システムプロパティの `kebab-case`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.11 | └ 標準出力が `検索機能<TAB>KensakuKinou` + 改行(`--case CamelCase`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.12 | └ 標準出力に何も出力されない(空文字列) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.13 | └ 出力(標準出力・出力ファイル)の改行はLF(`\n`。OSに関わらず) | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.14 | └ 標準出力が `検索<TAB>kensaku\n`(先頭のBOMは論理名に含まれず出力に残らない) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.15 | └ 出力が `顧客名<TAB>clientName` + 改行(`顧客=client`の辞書が優先され、`名=name`も適用される) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |
| OU | OU-2.16 | └ 出力が `顧客名<TAB>customerName` + 改行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  |
| OU | OU-2.17 | └ 標準出力が `顧客名<TAB>kokyakumei` + 改行(辞書なし、ローマ字フォールバック) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.18 | └ 置き換えられた既定値(存在しないファイル)は読み込まれず、辞書ファイルの誤りとならない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-2.19 | └ 出力ファイルの内容が `顧客検索<TAB>customerKensaku<TAB>検索` + 改行 + `顧客<TAB>customer<TAB>` + 改行(3列目に未登録語。ない場合は空) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[標準エラー出力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ちょうど1行(スタックトレースを含まない) |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ `エラー: 不正な--case値です` で始まる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ `エラー: {例外型名}: {メッセージ}` の形式(JDK例外は型名を付与。型名はOS/JDK依存のため `\w+Exception` で照合) |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ `入力ファイルが見つかりません` を含む |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ `辞書ファイルが見つかりません` を含む |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ `不正な--case値です` を含む |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.7 | └ `サポートされない辞書ファイル形式です` を含む |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.8 | └ 変換エラー時に `エラー: {メッセージ}` の1行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.9 | └ debugログレベル指定時にスタックトレースが出力される |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.10 | └ 何も出力されない(空文字列) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.11 | └ `エラー: 辞書ファイル(CSV形式)にUTF-8として解釈できないバイト列があります(1行目)` で始まる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.12 | └ 最初の誤り(`エラー: 辞書ファイルが見つかりません`)で始まり、`入力ファイルが見つかりません`・`不正な--case値です` を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.13 | └ `エラー: 入力ファイルが見つかりません` で始まる(`--case`の誤りより先に報告) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.14 | └ 不正な値 `bogus` を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.15 | └ `エラー: 標準入力にUTF-8として解釈できないバイト列があります(1行目)。文字コードをUTF-8にしてください` と完全一致(`InvalidInputException`は利用者向けとして例外型名を付けない) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.16 | └ `エラー: 入力ファイル(<パス>)にUTF-8として解釈できないバイト列があります(N行目)。文字コードをUTF-8にしてください` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[ヘルプ表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 空白除去後のヘルプ文字列に `既定値:camelCase` を含む |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 標準出力に `Usage: pnamegen` で始まり `--case` を含むヘルプが出力される |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 標準出力が `pnamegen ` + `VersionProvider.version()`(ビルド時に`version.properties`へ埋め込まれたバージョン)と一致する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ 表示されるバージョンが `数字.数字.数字` で始まる(`gradle.properties`の`version`が埋め込まれ、`(不明)`ではない。C36は標準出力全体が`pnamegen \d+\.\d+\.\d+.*`に一致することで確認) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.5 | └ 空白除去後のヘルプ文字列に `--dictionary=<dictionaryFile>[,<dictionaryFile>...]` と `複数回指定またはカンマ区切りで複数指定可` を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5 | **[describeの戻り値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ `辞書ファイル(CSV形式)の読み込みに失敗しました: a.csv (原因: AccessDeniedException: a.csv)` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ `IOException`(型名のみ) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.3 | └ `(原因: ` がちょうど10個(`IOException: e0 (原因: IOException: e1)` で始まり `(原因: IOException: e10)` で終わる) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.4 | └ 無限ループせずに終了し、`(原因: ` がちょうど10個(`IOException: A (原因: IOException: B) (原因: IOException: A)` で始まる) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.5 | └ `IllegalArgumentException`(型名のみ) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6 | **[テスト後処理(環境の復元)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ System.err が元のストリームに復元される(`@AfterEach`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |
| OU | OU-6.2 | └ システムプロパティがテスト前の値に復元される(finally) |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ConvertCommandTest#convertsSuccessfullyToOutputFile` — 辞書・`--case camelCase`・`--output`・入力ファイルを指定した正常変換
- C02: `ConvertCommandTest#defaultCaseStyleIsCamelCase` — `--case`省略時に既定値`camelCase`で変換(辞書なし、ローマ字フォールバック)
- C03: `ConvertCommandTest#defaultCaseStyleCanBeChangedBySystemProperty` — システムプロパティで既定のケーススタイルを`SNAKE_CASE`に変更
- C04: `ConvertCommandTest#helpShowsResolvedDefaultCaseStyle` — ヘルプに解決済みの既定値`camelCase`が表示される
- C05: `ConvertCommandTest#argumentErrorIsReportedAsSingleLineWithoutStackTrace` — 不正な`--case`(入力ファイルなし)のエラーが1行で報告される
- C06: `ConvertCommandTest#ioErrorIsReportedWithExceptionTypeAndWithoutStackTrace` — 出力先がディレクトリの入出力エラーが例外型名付きの1行で報告される
- C07: `ConvertCommandTest#describeIncludesTheCauseChain` — 利用者向け例外のメッセージに原因(JDK例外は型名付き)が連結される
- C08: `ConvertCommandTest#describeFallsBackToExceptionTypeWhenMessageIsMissing` — メッセージなしの例外は型名のみになる
- C09: `ConvertCommandTest#returnsNonZeroExitCodeWhenInputFileMissing` — 入力ファイルが存在しない場合のエラー
- C10: `ConvertCommandTest#returnsNonZeroExitCodeWhenDictionaryFileMissing` — 辞書ファイルが存在しない場合のエラー
- C11: `ConvertCommandTest#returnsNonZeroExitCodeForInvalidCaseValue` — 不正な`--case`(入力ファイルあり)のエラー
- C12: `ConvertCommandTest#returnsNonZeroExitCodeForUnsupportedDictionaryExtension` — サポート外拡張子の辞書ファイルのエラー
- C13: `ConvertCommandTest#acceptsCsvAndTsvDictionaries` — CSV・TSVの辞書を併用して変換する
- C14: `ConvertCommandTest#earlierDictionaryTakesPrecedenceForTheSameTerm` — 同じ見出し語は先に指定した辞書の訳語が優先される
- C15: `ConvertCommandTest#concatenatesMultipleInputFilesWithCustomDelimiter` — 複数入力ファイルの結果を指定順に、明示した区切り文字`,`で連結する
- C16: `CliProcessTest#convertsStandardInputToStandardOutput` — 別プロセスで標準入力を変換し標準出力へ書き出す(標準エラー出力は空)
- C17: `CliProcessTest#defaultCaseStyleCanBeChangedByEnvironmentVariable` — 環境変数`PNAMEGEN_CLI_DEFAULT_CASE_STYLE=snake_case`で既定のケーススタイルを変更
- C18: `CliProcessTest#systemPropertyTakesPrecedenceOverEnvironmentVariable` — システムプロパティ(`kebab-case`)が環境変数(`snake_case`)より優先される
- C19: `CliProcessTest#caseOptionTakesPrecedenceOverEnvironmentVariable` — `--case CamelCase`が環境変数(`snake_case`)より優先される
- C20: `CliProcessTest#errorIsReportedOnStandardErrorWithExitCode1AndNothingOnStandardOutput` — エラー時は終了コード1、標準エラー出力に1行、標準出力は空
- C21: `CliProcessTest#writesToOutputFileInsteadOfStandardOutput` — `--output`指定時はファイルに書き出し、標準出力は空
- C22: `ConvertCommandTest#convertsWithCsvDictionaryAlone` — `.csv`辞書1件のみを指定して変換する(`顧客,customer`)
- C23: `ConvertCommandTest#convertsWithTsvDictionaryAlone` — `.tsv`辞書1件のみを指定して変換する(`顧客<TAB>customer`)
- C24: `ConvertCommandTest#helpIsPrintedToStandardOutputWithExitCode0` — `--help`で終了コード0、ヘルプは`CommandLine#setOut`の出力先(標準出力)に出て標準エラー出力は空
- C25: `ConvertCommandTest#conversionErrorIsReportedAsSingleLine` — Shift_JISの`.csv`辞書による変換エラー(`PhysicalNameConversionException`)が1行で報告される
- C26: `ConvertCommandTest#invalidDefaultCaseStyleFromSystemPropertyIsReportedAsArgumentError` — システムプロパティの既定値に不正なトークン`bogus`を設定し`--case`を省略すると引数エラー
- C27: `ConvertCommandTest#dictionaryErrorIsReportedFirstWhenSeveralArgumentsAreInvalid` — 辞書ファイル・入力ファイル・`--case`がすべて誤っている場合、辞書ファイルの誤りのみを報告する
- C28: `ConvertCommandTest#inputFileErrorIsReportedBeforeInvalidCaseValue` — 入力ファイル・`--case`がともに誤っている場合、入力ファイルの誤りを報告する
- C29: `ConvertCommandTest#describeFollowsAtMostTenCauses` — 原因の連鎖が10段を超える場合、`(原因: `は10個まで
- C30: `ConvertCommandTest#describeTerminatesOnCyclicCauseChain` — 原因が循環参照していても終了し、`(原因: `は10個まで
- C31: `ConvertCommandTest#describeFallsBackToExceptionTypeWhenUserFacingMessageIsEmpty` — メッセージが空の`IllegalArgumentException`は型名にフォールバックする
- C32: `CliProcessTest#stackTraceIsShownOnStandardErrorOnlyAtDebugLogLevel` — debugログレベル指定時は`エラー:`行に続いてスタックトレース(`at `行)が標準エラー出力に出る
- C33: `CliProcessTest#helpIsPrintedToStandardOutputWithExitCode0` — 別プロセスで`--help`を指定すると終了コード0、ヘルプは標準出力、標準エラー出力は空
- C34: `ConvertCommandTest#versionIsPrintedToStandardOutputWithExitCode0`（`@ValueSource`: `-V`） — `-V`で終了コード0、`pnamegen {バージョン}`が標準出力に出て標準エラー出力は空
- C35: `ConvertCommandTest#versionIsPrintedToStandardOutputWithExitCode0`（`@ValueSource`: `--version`） — `--version`で終了コード0、`pnamegen {バージョン}`が標準出力に出て標準エラー出力は空
- C36: `CliProcessTest#versionIsPrintedToStandardOutputWithExitCode0` — 別プロセスで`-V`を指定すると終了コード0、標準出力が`pnamegen 数字.数字.数字…`、標準エラー出力は空
- C37: `CliProcessTest#rejectsNonUtf8StandardInputInsteadOfConvertingGarbledText` — 別プロセスでShift_JISの標準入力を与えると、文字化けしたまま変換せず終了コード1、標準出力は空、標準エラー出力は`エラー: 標準入力に…(1行目)…`の1行
- C38: `CliProcessTest#skipsLeadingByteOrderMarkOfStandardInput` — 別プロセスで先頭BOM付きの標準入力を与えると、BOMを読み飛ばし`検索<TAB>kensaku\n`を出力する
- C39: `ConvertCommandTest#commaSeparatedDictionaryOptionKeepsPriorityOrder` — `--dictionary=<first>,<second>`のカンマ区切りで2件を指定すると、先の辞書(`顧客=client`)が優先され、後の辞書(`名=name`)も適用される(`顧客名<TAB>clientName`)
- C40: `ConvertCommandTest#dictionaryPathsAreStrippedAndEmptyElementsIgnored` — `--dictionary " <パス> , ,"`と`--dictionary=`を指定すると、パスの前後の空白を除き、空の要素を無視して変換する(エラーにならない)
- C41: `ConvertCommandTest#defaultDictionaryCanBeGivenBySystemProperty` — `--dictionary`を省略し、システムプロパティ`pnamegen.dictionary`で既定の辞書を指定して変換する
- C42: `ConvertCommandTest#dictionaryOptionReplacesDefaultDictionaryFromSystemProperty` — システムプロパティの既定値(存在しないファイル)は`--dictionary`の指定で置き換えられ、読み込まれない
- C43: `ConvertCommandTest#helpShowsDictionaryCanBeRepeatedOrCommaSeparated` — `--help`のヘルプに`--dictionary=<dictionaryFile>[,<dictionaryFile>...]`と`複数回指定またはカンマ区切りで複数指定可`が表示される
- C44: `CliProcessTest#dictionaryCanBeGivenByEnvironmentVariable` — 別プロセスで環境変数`PNAMEGEN_DICTIONARY`にカンマ区切りで2件を指定すると、先の辞書が優先されて変換する(`顧客名<TAB>clientName`)
- C45: `CliProcessTest#dictionaryOptionTakesPrecedenceOverEnvironmentVariable` — `--dictionary`が環境変数`PNAMEGEN_DICTIONARY`(存在しないファイル)より優先される
- C46: `CliProcessTest#dictionarySystemPropertyTakesPrecedenceOverEnvironmentVariable` — システムプロパティ`pnamegen.dictionary`が環境変数`PNAMEGEN_DICTIONARY`(存在しないファイル)より優先される
- C47: `CliProcessTest#emptyDictionaryEnvironmentVariableMeansNoDictionary` — 環境変数`PNAMEGEN_DICTIONARY`が空文字列の場合は辞書なしとして変換する(`顧客名<TAB>kokyakumei`)
- C48: `ConvertCommandTest#showUnregisteredOptionAddsUnregisteredTermsColumn` — `--show-unregistered`で未登録語の列が追加される

## 3. 変換メモ・抜け漏れ/要確認事項
- 列分割: 各`@Test`は単一の入力パターン・単一の検証組合せのため、1メソッド=1列とした(追加したC13〜C21も同様)。C05とC11はいずれも不正な`--case`だが、入力ファイルの有無と検証内容(1行・前方一致 / 部分一致)が異なるため別列のまま残した(実質的に重複)。
- IN-6.3(`--output`未指定)・IN-3.3(入力ファイル未指定)に◯を付けた列(C05、C09〜C12)は、いずれも`buildArguments`の検証で失敗し、標準入力の読込みや標準出力への書込みには到達しない。C20も同様に`--case`の検証で失敗する。標準入力から読み込み標準出力へ書き出す正常系(IN-3.3 + IN-6.3 → OU-2.4)は、今回追加したテスト(C16〜C19)で解消。
- `--delimiter`の既定値(タブ)はC01〜C03等の出力内容(`<TAB>`区切り)で間接的に確認されている。明示指定(IN-7.2)はC15で解消。
- 今回追加したテストで解消: 環境変数による既定値変更(IN-5.3、C17)、システムプロパティと環境変数の優先順位(IN-5.4、C18)、`--case`と環境変数の優先順位(IN-5.6、C19)、`.csv`/`.tsv`辞書(IN-2.5、C13)、辞書の複数指定と先勝ち(IN-2.6、C13・C14)、複数入力ファイル(IN-3.4、C15)、`PnamegenCliApplication#main`経由の終了コード伝播(IN-1.4、C16〜C21: 0と1の両方)。
- 未網羅(READMEに記載あり・テストなし): `-h`/`-V`(IN-10.2)、debugログレベルでのスタックトレース出力(OU-3.9)。CSV・TSV辞書はC13で併用した形のみ確認しており、各形式単独での指定はない。
  - → 今回追加したテストで解消: `--help`(IN-10.4 → OU-4.2、C24・C33)、debugログレベルでのスタックトレース出力(IN-10.5 → OU-3.9、C32。debug指定なしで1行のみになることは既存のC05・C20で確認済み)、CSV・TSV辞書の各形式単独での指定(IN-2.7・IN-2.8、C22・C23)。`-V`は下記「意図的にテストしない項目」を参照。
- 未網羅(コード上の分岐・テストなし): `PhysicalNameConversionException`による「変換エラー」分岐(IN-10.1 → OU-3.8)、原因の連鎖の上限10段(`MAX_CAUSE_DEPTH`)・循環参照(IN-9.4)、メッセージが空の利用者向け例外で型名にフォールバックする分岐(IN-9.3)、既定値に不正トークンを設定した場合(IN-5.5)、想定外の実行時例外をpicocli既定処理に委ねる挙動(IN-10.3)。
  - → 今回追加したテストで解消: 「変換エラー」分岐(IN-2.9・IN-10.1 → OU-3.8・OU-3.11、C25)、原因の連鎖の上限10段・循環参照(IN-9.4〜IN-9.6 → OU-5.3・OU-5.4、C29・C30)、メッセージが空の利用者向け例外の型名フォールバック(IN-9.3 → OU-5.5、C31。`IllegalArgumentException`のみ)、既定値に不正トークンを設定した場合(IN-5.5 → OU-3.14、C26。システムプロパティで設定)。IN-10.3は下記「意図的にテストしない項目」を参照。
- 未網羅(検証順序): 辞書ファイル→入力ファイル→`--case`の順に検証するが、複数の誤りを同時に含むケース(どのメッセージが優先されるか)のテストはない。
  - → 今回追加したテストで解消: 辞書ファイル・入力ファイル・`--case`がすべて誤っている場合は辞書ファイルの誤りのみ(C27 → OU-3.12)、入力ファイル・`--case`が誤っている場合は入力ファイルの誤り(C28 → OU-3.13)を報告することを確認した。
- 未網羅(残存): メッセージが空の`PhysicalNameConversionException`(IN-9.3の後半)、環境変数で不正な既定値を設定した場合(IN-5.5の環境変数側)、辞書ファイルの「存在しない」と「サポート外拡張子」が同時にある場合の順序、`-h`(短縮形。IN-10.2の`-h`側)。
- 意図的にテストしない項目:
  - `-V`/`--version`(IN-10.2の`-V`側): `@Command`に`version`が定義されておらず、表示内容の期待値を仕様から導けないため。(当時はバージョン表記の仕様が未定義だった。下記のとおり解消済み)
    - → 仕様を決定し実装(今回のテストで検証): バージョンをルートの`gradle.properties`(`version=0.0.0`)で定義し、ビルド時に`cli/src/main/resources/cherry/pnamegen/cli/version.properties`へ埋め込み、`@Command(versionProvider = VersionProvider.class)`で`pnamegen {バージョン}`と表示する(埋め込まれていない場合は`(不明)`)。`-V`・`--version`(IN-10.6・IN-10.7 → OU-4.3・OU-4.4、C34〜C36)。jarのファイル名にはバージョンを含めず、マニフェストに`Implementation-Title`/`Implementation-Version`を付与する(マニフェストの内容はテストで未確認)。`(不明)`となる分岐(リソースなし・未展開の`${version}`)はテストで未確認(ビルド経由のテストでは常に埋め込まれるため)。
  - 想定外の実行時例外をpicocli既定処理に委ねる挙動(IN-10.3): picocliライブラリの既定の振る舞いであり、本コマンドの仕様ではないため(想定外の例外を意図的に起こす手段もプロダクションコードにない)。
  - 標準入力の読込み中の`IOException`: `System.in`を読込み失敗させる手段がテストから用意できず、エラー報告の経路は出力先の入出力エラー(C06)と共通のため。
  - `module-info.java`の内容、ArchUnitルールの拡張: 振る舞いではなく構成・アーキテクチャ制約であり、本PCLの対象外のため(ArchUnitは`ArchitectureTest`で別途確認)。
- C02・C04・C13〜C15は、テスト実行環境でシステムプロパティ`pnamegen.cli.default-case-style`および環境変数`PNAMEGEN_CLI_DEFAULT_CASE_STYLE`が未設定であることを前提としている(IN-5.2)。→ 解消: `ConvertCommandTest`に`@BeforeEach requireDefaultCaseStyleNotConfiguredByEnvironment`を追加し、`assumeTrue(System.getenv(PNAMEGEN_CLI_DEFAULT_CASE_STYLE) == null)`で環境変数が設定された環境ではテストを実行しない(失敗ではなくスキップ)ようにした。環境変数はJVM内で変更できないため、環境変数による既定値の変更は`CliProcessTest`(C17〜C19)で子プロセスを使って検証する。システムプロパティは各テストが設定時に`finally`で復元する(OU-6.2)。
  - → 同様に、`--dictionary`省略時の既定値(システムプロパティ`pnamegen.dictionary`・環境変数`PNAMEGEN_DICTIONARY`)が未設定で辞書なしとなることも前提としている(IN-11.7)。`ConvertCommandTest`に`@BeforeEach requireDefaultDictionaryNotConfiguredByEnvironment`を追加し、`assumeTrue(System.getenv(PNAMEGEN_DICTIONARY) == null)`で環境変数が設定された環境ではテストを実行しない(スキップ)ようにした。`CliProcessTest`は子プロセスの環境変数から`PNAMEGEN_CLI_DEFAULT_CASE_STYLE`に加えて`PNAMEGEN_DICTIONARY`も除いてから起動する。環境変数による既定の辞書は`CliProcessTest`(C44〜C47)で検証する。
- C06のエラーメッセージの例外型名(macOS/Linuxで出力先がディレクトリの場合は`FileSystemException`)はOS/JDK実装依存。→ 解消: アサーションを`エラー: \w+Exception: .+`への一致に変更し、例外型名に依存しない検証とした(OU-3.3の文言を併せて調整)。
- OU-6(System.err・システムプロパティの復元)はテスト側の後処理であり、プロダクションコードの振る舞いではないが、事後状態の確認として記載した。C03ではシステムプロパティを変更するため、並列実行時に他テストへ影響し得る点に留意。`CliProcessTest`(C16〜C21、C32、C33、C36〜C38、C44〜C47)は別プロセスで実行するため、OU-6の対象外。
- DIFF_SYNC(差分反映): 既存列C01〜C12は番号を維持し、`ConvertCommandTest`の追加3メソッドをC13〜C15、新規の`CliProcessTest`6メソッドをC16〜C21として追加した。行はIN-4.4、IN-5.6、IN-8.3〜IN-8.6、OU-2.5〜OU-2.12、OU-3.10を追加し、IN-1.4・IN-2.6・IN-4.2・IN-8の文言を調整した。
- DIFF_SYNC(差分反映): 既存列C01〜C21は番号を維持し、`ConvertCommandTest`の追加10メソッドをC22〜C31、`CliProcessTest`の追加2メソッドをC32・C33として追加した。行はIN-2.7〜IN-2.9、IN-9.5・IN-9.6、IN-10.4・IN-10.5、OU-3.11〜OU-3.14、OU-4.2、OU-5.3〜OU-5.5を追加した(既存行の削除・文言変更なし)。C32は`--case bogus`の引数エラーをdebugログレベルで実行するため、IN-4.2・OU-3.2(1行目)にも◯を付けた。
- DIFF_SYNC(差分反映): 既存列C01〜C33は番号を維持し、`ConvertCommandTest#versionIsPrintedToStandardOutputWithExitCode0`(`@ValueSource`2値`-V`/`--version`を分割)をC34・C35、`CliProcessTest#versionIsPrintedToStandardOutputWithExitCode0`をC36として追加した。行はIN-10.6・IN-10.7、OU-4.3・OU-4.4を追加した(既存行の削除・文言変更なし。IN-10.2は`-h`/`-V`の総称として◯なしのまま残した)。対象クラスに`VersionProvider.java`を追記した。
- DIFF_SYNC(差分反映): 列の追加なし(C01〜C36は番号・対応テストとも維持)。`ConvertCommandTest`の環境変数前提の`assumeTrue`化とC06のアサーション緩和を反映し、OU-3.3の文言を調整した。要確認事項3件(`-V`のバージョン表記、環境変数の前提、C06の例外型名のOS依存)を解消として記載した。
- 出力の改行がOS依存(`System.lineSeparator()`)だった点 → 解消(仕様変更): `LineConverter`の出力の改行をOSに関わらずLFに固定した。出力内容を検証する既存列(C01〜C03、C13〜C19、C21〜C23)は期待値の行末を`System.lineSeparator()`から`\n`に変更したため、「出力の改行はLF」(OU-2.13)に◯を付けた。本PCLには行末を`System.lineSeparator()`と明記した行がないため、「[仕様変更]」とする行はない(OU-2.1〜OU-2.11の「+ 改行」はLFを指す)。
- 標準入力がUTF-8でない場合に、文字化けしたまま変換し終了コード0となっていた不具合 → 解消(コード修正): 入力をUTF-8として厳密に復号し、不正なバイト列は`InvalidInputException`とする。`describe`は`InvalidInputException`を利用者向けの例外として扱い、メッセージをそのまま(例外型名を付けずに)1行で表示し終了コード1を返す(IN-8.8 → OU-1.2・OU-2.12・OU-3.1・OU-3.15、C37)。
- 入力ファイルがUTF-8でない場合に`MalformedInputException: Input length = 1`という分かりにくいエラーになっていた点 → 解消(コード修正): `入力ファイル(<パス>)に…(N行目)…`のメッセージになる。メッセージ内容は`docs/pcl/cli/LineConverter.md`のC11で確認しており、`ConvertCommand`経由の入力ファイルでの表示(IN-8.9 → OU-3.16)は本PCLのテストでは未確認のため◯なしとした。
- 標準入力先頭のBOMが1行目の論理名に残っていた点 → 解消(コード修正): BOMを読み飛ばす(IN-8.7 → OU-2.14、C38)。入力ファイル先頭のBOMは`docs/pcl/cli/LineConverter.md`のC10で確認している。
- DIFF_SYNC(差分反映): 既存列C01〜C36は番号を維持し、`CliProcessTest`の追加2メソッドをC37・C38として追加した。行はIN-8.7〜IN-8.9、OU-2.13・OU-2.14、OU-3.15・OU-3.16を追加し、既存列の出力内容の検証をLFとしてOU-2.13に反映した(既存行の削除・文言変更なし)。関連クラスに`InvalidInputException.java`を追記した。
- 列分割: C39〜C47はいずれも単一の入力パターン・単一の検証組合せのため、1メソッド=1列とした。C42・C45・C46は、既定値に存在しないファイルを設定し、それが読み込まれれば辞書ファイルの誤り(終了コード1)となることを利用して、既定値が置き換えられた(または優先されなかった)ことを確認している(OU-2.18)。
- C41・C42はシステムプロパティ`pnamegen.dictionary`を変更し、`finally`で復元する(OU-6.2)。C03と同様、並列実行時に他テストへ影響し得る点に留意。
- IN-11.7(既定値が未設定で辞書なし)は、IN-2.1(`--dictionary`未指定)に◯を付けた列のうち既定値を設定しない列すべてに◯を付けた(既存列を含む。`ConvertCommandTest`は`assumeTrue`、`CliProcessTest`は子プロセスの環境変数の除去により前提を満たす)。
- 未網羅(残存): `--dictionary`の複数回指定とカンマ区切りの混在(例: `--dictionary a,b --dictionary c`)での優先順位(cliではC39とC13・C14の組合せから推定。webでは`docs/pcl/web/DictionaryConfiguration.md`のC03で読み替えのみ確認)、環境変数の値に前後の空白・空の要素を含む場合(cliの`--dictionary`の値と同じ処理を通るため、C40で代替)、既定値に存在しないファイルを設定し`--dictionary`を省略した場合のエラー(辞書ファイルの誤りの報告はC10で確認済み)。
- DIFF_SYNC(差分反映): 既存列C01〜C38は番号を維持し、`ConvertCommandTest`の追加5メソッドをC39〜C43、`CliProcessTest`の追加4メソッドをC44〜C47として追加した。行はIN-2.10〜IN-2.12、IN-8.10、IN-11(見出し)・IN-11.1〜IN-11.7、OU-2.15〜OU-2.18、OU-4.5を追加し、既存列にはIN-11.7の◯のみを追加した(既存行の削除・文言変更なし)。`--dictionary`の値の型が`List<Path>`から`List<String>`(`split=","`)に変わったが、既存列の入力・期待結果に影響はない。
- DIFF_SYNC(差分反映): 既存列C01〜C47は番号を維持し(`--show-unregistered`は未指定)、`ConvertCommandTest`の追加1メソッドをC48として追加した。行はIN-8.11・IN-10.8・OU-2.19を追加した。未登録語の抽出の規則は`docs/pcl/core/PhysicalNameConverter.md`のC43〜C47、出力の形式の詳細は`docs/pcl/cli/LineConverter.md`のC12で確認している。
