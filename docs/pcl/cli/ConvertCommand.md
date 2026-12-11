# PCL: ConvertCommand

- 対象クラス: `cli/src/main/java/cherry/pnamegen/cli/ConvertCommand.java`(関連: `cli/src/main/java/cherry/pnamegen/cli/PnamegenCliApplication.java`、`cli/src/main/java/cherry/pnamegen/cli/CliArguments.java`)
- テストクラス: `cli/src/test/java/cherry/pnamegen/cli/ConvertCommandTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: picocliのコマンドとしてオプション/位置引数を受け取り、検証して`CliArguments`を組み立て、`PhysicalNameConverter`を生成して`LineConverter`に変換を委譲する。想定内のエラー(引数・入出力・変換)は原因の連鎖を含む1行のメッセージを標準エラー出力に出し、終了コード1を返す。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出し方法]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ picocli `CommandLine#execute(引数)` で実行 | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ picocli `CommandLine#getUsageMessage()` でヘルプ文字列を取得 |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `ConvertCommand.describe(Throwable)` を直接呼び出し |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-1.4 | └ `PnamegenCliApplication#main` 経由で実行(System.exitで終了) |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[--dictionary]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 未指定 |  | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ |  | ◯ |  |
| IN | IN-2.2 | └ 存在する `.properties` ファイル1件(`顧客=customer`) | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 存在しないファイル |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 存在するがサポート外の拡張子(`.txt`) |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.5 | └ `.csv` / `.tsv` ファイル |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 複数回指定 |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[入力ファイル(位置引数)]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 存在するファイル1件 | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  | ◯ |  |
| IN | IN-3.2 | └ 存在しないファイル |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.3 | └ 未指定(標準入力から読込む指定) |  |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |
| IN | IN-3.4 | └ 複数ファイル指定 |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[--case]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 有効なトークン(`camelCase`)を指定 | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |
| IN | IN-4.2 | └ 不正なトークン(`not-a-case`)を指定 |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-4.3 | └ 省略 |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |
| IN | IN-5 | **[--case省略時の既定値の解決元]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ システムプロパティ `pnamegen.cli.default-case-style=SNAKE_CASE` |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ システムプロパティ・環境変数とも未設定(→ `camelCase`) |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-5.3 | └ 環境変数 `PNAMEGEN_CLI_DEFAULT_CASE_STYLE` のみ設定 |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.4 | └ システムプロパティと環境変数の両方を設定(システムプロパティ優先) |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.5 | └ 既定値に不正なトークンを設定 |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6 | **[--output]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 書き込み可能なファイルパス | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-6.2 | └ 既存ディレクトリ(書き込み不可) |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-6.3 | └ 未指定(標準出力) |  |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-7 | **[--delimiter]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-7.1 | └ 未指定(既定値: タブ) | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-7.2 | └ 明示指定 |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8 | **[入力ファイルの内容]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.1 | └ 辞書登録語 `顧客` の1行 | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |
| IN | IN-8.2 | └ 辞書未登録語 `検索機能` の1行(ローマ字フォールバック) |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-9 | **[describeに渡す例外]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-9.1 | └ メッセージありの `PhysicalNameConversionException`、原因はパスのみをメッセージに持つ `AccessDeniedException` |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-9.2 | └ メッセージなし・原因なしの `IOException` |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-9.3 | └ メッセージが空の `IllegalArgumentException` / `PhysicalNameConversionException` |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-9.4 | └ 原因の連鎖が10段超、または循環参照 |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10 | **[その他の実行条件]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10.1 | └ 変換処理で `PhysicalNameConversionException` が発生(辞書ファイルの読込失敗等) |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10.2 | └ `-h` / `-V` を指定 |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-10.3 | └ 想定外の実行時例外が発生 |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[終了コード]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 0(正常終了) | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 1(エラー終了) |  |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2 | **[変換結果の出力]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 出力ファイルの内容が `顧客<TAB>customer` + 改行 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 出力ファイルの内容が `検索機能<TAB>kensakuKinou` + 改行 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 出力ファイルの内容が `検索機能<TAB>KENSAKU_KINOU` + 改行 |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 変換結果が標準出力に出力され、標準出力にはそれ以外が出ない |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[標準エラー出力]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ちょうど1行(スタックトレースを含まない) |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ `エラー: 不正な--case値です` で始まる |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ `エラー: FileSystemException: ` で始まる(JDK例外は型名を付与) |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.4 | └ `入力ファイルが見つかりません` を含む |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.5 | └ `辞書ファイルが見つかりません` を含む |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.6 | └ `不正な--case値です` を含む |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.7 | └ `サポートされない辞書ファイル形式です` を含む |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.8 | └ 変換エラー時に `エラー: {メッセージ}` の1行 |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.9 | └ debugログレベル指定時にスタックトレースが出力される |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[ヘルプ表示]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 空白除去後のヘルプ文字列に `既定値:camelCase` を含む |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[describeの戻り値]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ `辞書ファイル(CSV形式)の読み込みに失敗しました: a.csv (原因: AccessDeniedException: a.csv)` |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5.2 | └ `IOException`(型名のみ) |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-6 | **[テスト後処理(環境の復元)]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ System.err が元のストリームに復元される(`@AfterEach`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-6.2 | └ システムプロパティがテスト前の値に復元される(finally) |  |  | ◯ |  |  |  |  |  |  |  |  |  |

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

## 3. 変換メモ・抜け漏れ/要確認事項
- 列分割: 各`@Test`は単一の入力パターン・単一の検証組合せのため、1メソッド=1列とした。C05とC11はいずれも不正な`--case`だが、入力ファイルの有無と検証内容(1行・前方一致 / 部分一致)が異なるため別列のまま残した(実質的に重複)。
- IN-6.3(`--output`未指定)・IN-3.3(入力ファイル未指定)に◯を付けた列(C05、C09〜C12)は、いずれも`buildArguments`の検証で失敗し、標準入力の読込みや標準出力への書込みには到達しない。標準入力から読み込み標準出力へ書き出す正常系(IN-3.3 + IN-6.3 → OU-2.4)はコマンド経由で未網羅。
- `--delimiter`の既定値(タブ)はC01〜C03の出力ファイル内容(`<TAB>`区切り)で間接的に確認されているが、`--delimiter`の明示指定(IN-7.2)はコマンド経由で未網羅(`LineConverterTest`側で`CliArguments`直接指定により確認)。
- 未網羅(READMEに記載あり・テストなし): 環境変数`PNAMEGEN_CLI_DEFAULT_CASE_STYLE`による既定値変更(IN-5.3)、システムプロパティと環境変数の優先順位(IN-5.4)、`.csv`/`.tsv`辞書(IN-2.5)、辞書の複数指定(IN-2.6)、複数入力ファイル(IN-3.4)、`-h`/`-V`(IN-10.2)、debugログレベルでのスタックトレース出力(OU-3.9)、`PnamegenCliApplication#main`経由の終了コード伝播(IN-1.4)。
- 未網羅(コード上の分岐・テストなし): `PhysicalNameConversionException`による「変換エラー」分岐(IN-10.1 → OU-3.8)、原因の連鎖の上限10段(`MAX_CAUSE_DEPTH`)・循環参照(IN-9.4)、メッセージが空の利用者向け例外で型名にフォールバックする分岐(IN-9.3)、既定値に不正トークンを設定した場合(IN-5.5)、想定外の実行時例外をpicocli既定処理に委ねる挙動(IN-10.3)。
- 未網羅(検証順序): 辞書ファイル→入力ファイル→`--case`の順に検証するが、複数の誤りを同時に含むケース(どのメッセージが優先されるか)のテストはない。
- [要確認: C02・C04は、テスト実行環境でシステムプロパティ`pnamegen.cli.default-case-style`および環境変数`PNAMEGEN_CLI_DEFAULT_CASE_STYLE`が未設定であることを前提としている(IN-5.2)。環境変数が設定された環境ではテストが失敗し得るが、テスト側でその前提を保証していない]
- [要確認: C06のエラーメッセージ`FileSystemException`はOS/JDK実装依存(macOS/Linuxで出力先がディレクトリの場合)。Windows等では`AccessDeniedException`等になる可能性がある]
- OU-6(System.err・システムプロパティの復元)はテスト側の後処理であり、プロダクションコードの振る舞いではないが、事後状態の確認として記載した。C03ではシステムプロパティを変更するため、並列実行時に他テストへ影響し得る点に留意。
