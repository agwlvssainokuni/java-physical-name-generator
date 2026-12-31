# PCL: McpServerCommand

- 対象クラス: `mcp/src/main/java/cherry/pnamegen/mcp/McpServerCommand.java`
- 関連クラス: `mcp/src/main/java/cherry/pnamegen/mcp/PnamegenMcpApplication.java`、`mcp/src/main/java/cherry/pnamegen/mcp/VersionProvider.java`、`mcp/src/main/java/cherry/pnamegen/mcp/ErrorMessages.java`
- テストクラス: `mcp/src/test/java/cherry/pnamegen/mcp/McpServerCommandTest.java`、`mcp/src/test/java/cherry/pnamegen/mcp/McpProcessTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C11)
- 概要: mcpのコマンド。オプションの解釈、辞書の読み込み、標準入出力で通信するMCPサーバの起動を担う。`McpProcessTest`は別プロセスとして起動して検証する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[起動の方法]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 同じJVMの中で実行 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 別プロセスとして起動 |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[オプション]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `-V` | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ `--help` |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ `--dictionary` を省略 |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |
| IN | IN-2.4 | └ `--dictionary` に空文字列 |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ `--dictionary` を2回指定(1回目はカンマ区切りで、前後の空白・空の要素を含む) |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ `--dictionary` に1件 |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[省略時の既定値]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ システムプロパティ `pnamegen.dictionary` を指定 |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-3.2 | └ 環境変数 `PNAMEGEN_DICTIONARY` を指定(カンマ区切りで2件) |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 環境変数 `PNAMEGEN_DICTIONARY` を指定(優先される指定とは別の辞書) |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-3.4 | └ いずれも未指定 |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-4 | **[辞書ファイル]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 存在しない |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.2 | └ サポートされない形式(`.txt`) |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.3 | └ UTF-8として不正なバイト列を含む |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-5 | **[標準入力]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 起動直後に終わる |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ `initialize`、`convert_names`(`顧客名`)の要求の後に閉じる |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1 | **[標準出力]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `pnamegen-mcp <ビルド時に埋め込まれたバージョン>` | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `Usage: pnamegen-mcp ` で始まり、`--dictionary` の説明を含む |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 要求への応答のみを出力し、余分な出力がない |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ 起動後に `System.out` へ書いた内容は出力されない |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 何も出力しない |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-2 | **[変換結果]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `kokyakumei`(辞書なし) |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ `clientName`(先に指定した辞書を優先) |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ `customerName`(環境変数の1件目を優先) |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ `customerName`(システムプロパティを環境変数より優先) |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.5 | └ `customerName`(`--dictionary` をシステムプロパティ・環境変数より優先) |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[標準エラー出力]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 起動後に `System.out` へ書いた内容が出力される |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 何も出力しない |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.3 | └ `エラー: 辞書ファイルが見つかりません: <パス>` の1行 |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.4 | └ `エラー: サポートされない辞書ファイル形式です(.properties/.csv/.tsvのみ対応): <パス>` の1行 |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.5 | └ `エラー: 辞書ファイル(CSV形式)にUTF-8として解釈できないバイト列があります(1行目)。…: <パス>` の1行 |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[終了]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 終了コード0 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-4.2 | └ 標準入力が閉じられるとプロセスが終了する |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-4.3 | └ 終了コード1 |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `McpServerCommandTest#versionOptionShowsTheVersionEmbeddedAtBuildTime` — バージョンの表示
- C02: `McpServerCommandTest#helpOptionShowsUsage` — ヘルプの表示
- C03: `McpServerCommandTest#outputOfOthersToStandardOutputIsRedirectedToStandardErrorOnceTheServerIsStarted` — サーバの起動後は、通信以外の標準出力への出力を標準エラー出力に回す
- C04: `McpProcessTest#servesOverStandardInputAndOutputUntilInputIsClosed` — 標準入出力で通信し、標準入力が閉じられると終了する
- C05: `McpProcessTest#dictionaryOptionAcceptsRepetitionAndCommasAndIgnoresBlanks` — `--dictionary`の複数回・カンマ区切りの指定
- C06: `McpProcessTest#dictionaryCanBeGivenByEnvironmentVariable` — 環境変数による指定
- C07: `McpProcessTest#dictionarySystemPropertyTakesPrecedenceOverEnvironmentVariable` — システムプロパティは環境変数より優先
- C08: `McpProcessTest#dictionaryOptionTakesPrecedenceOverSystemPropertyAndEnvironmentVariable` — `--dictionary`は既定値より優先
- C09: `McpProcessTest#failsToStartWhenDictionaryDoesNotExist` — 辞書ファイルが存在しない
- C10: `McpProcessTest#failsToStartWhenDictionaryFormatIsNotSupported` — 辞書ファイルの形式がサポート対象外
- C11: `McpProcessTest#failsToStartWhenDictionaryCannotBeRead` — 辞書ファイルを読み込めない

## 3. 変換メモ・抜け漏れ/要確認事項
- 辞書の指定方法はcli・webと共通([ConvertCommand](../cli/ConvertCommand.md)、[DictionaryConfiguration](../web/DictionaryConfiguration.md))。
- テストなし: バージョンが埋め込まれていない場合の表示(`(不明)`。cliと同じ実装)、処理中の要求がある状態で標準入力が閉じられた場合(MCP SDKの仕様により、応答を返さずに終了することがある)。
- 別プロセスのテストはクラスパス上で実行する。実行可能jar(`mcp.jar`)での起動は、リリース時にバージョンの表示で確認する(`.github/workflows/release.yml`)。
