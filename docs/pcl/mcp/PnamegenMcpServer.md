# PCL: PnamegenMcpServer

- 対象クラス: `mcp/src/main/java/cherry/pnamegen/mcp/PnamegenMcpServer.java`
- 関連クラス: `mcp/src/main/java/cherry/pnamegen/mcp/PnamegenTool.java`、`mcp/src/main/java/cherry/pnamegen/mcp/ToolArguments.java`、`mcp/src/main/java/cherry/pnamegen/mcp/ErrorMessages.java`
- テストクラス: `mcp/src/test/java/cherry/pnamegen/mcp/PnamegenMcpServerTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C28)
- 概要: `PnamegenTool`群をMCPサーバとして公開する。初期化への応答(サーバの情報・使い方)、ツールの一覧、ツールの呼び出し(入出力のスキーマによる検証はMCP SDKが行う)、想定内のエラーの変換を担う。実際にJSON-RPCのメッセージをやり取りして検証する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[辞書の指定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `basic.properties` の1件(絶対パス) | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 相対パス2件(`..` を含む) |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ なし |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `initialize`(2025-11-25版) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ `tools/list` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ `tools/call`(正しい引数) |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ `tools/call`(`arguments` を省略) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ `tools/call`(不正な引数) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.6 | └ `tools/call`(辞書ファイルを削除した後の `reload_dictionary`、続けて `convert_names`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.7 | └ `tools/call`(存在しないツール) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.8 | └ `server/discover`(2026-07-28版以降の方式)、続けて `initialize` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[ツールと引数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `convert_names`(1件) |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ `convert_names`(未登録語・空文字列・内訳あり) |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ `convert_names`(上限の200件) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ `convert_names`(上限の1,000文字) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ `lookup_terms`(一致あり・なし) |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ `lookup_terms`(上限の100語・`limit` 100) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ `lookup_terms`(`limit` が `1.0`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ `reload_dictionary` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ `convert_names`: `names` なし |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ `convert_names`: `names` が0件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ `convert_names`: `names` が配列でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.12 | └ `convert_names`: `names` が201件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.13 | └ `convert_names`: 1,001文字の論理名 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.14 | └ `convert_names`: `caseStyle` が選択肢にない(大文字・小文字の違い) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.15 | └ `convert_names`: 未定義の引数 `case` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.16 | └ `lookup_terms`: 空文字列の語 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.17 | └ `lookup_terms`: `terms` が101件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.18 | └ `lookup_terms`: `limit` が0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.19 | └ `lookup_terms`: `limit` が101 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.20 | └ `reload_dictionary`: 未定義の引数 `path` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[初期化の応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 要求したプロトコルの版 `2025-11-25` で応答する | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ サーバの名前 `pnamegen` とビルド時のバージョンを示す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `tools` の機能を示し、一覧の変更の通知は行わない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[使い方(instructions)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 3つのツールの名前を含む | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 辞書ファイルを、優先順に正規化した絶対パスで示す | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 辞書がなく、すべての日本語をローマ字で変換することを示す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[ツールの一覧]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `convert_names` / `lookup_terms` / `reload_dictionary` の3件で、説明と入出力のスキーマを持つ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ `readOnlyHint` は、`reload_dictionary` のみ `false` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[ツールの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ エラーではなく、出力スキーマに適合する構造化出力を返す |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 構造化出力と同じ内容を、テキスト(JSON)でも返す |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 辞書1件の件数を返す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ エラー(`isError`)とし、該当する引数の名前を示す。構造化出力は含まない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-4.5 | └ エラー(`isError`)とし、以前の辞書を使い続けることを示す。続く変換は以前の辞書で成功する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5 | **[JSON-RPCのエラー]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ `-32602`(不正なパラメータ) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5.2 | └ `-32601`(未対応のメソッド)。その後の `initialize` は成功する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `PnamegenMcpServerTest#initializeShowsServerInfoAndHowToUseTheServer` — 初期化の応答でサーバの情報と使い方を示す
- C02: `PnamegenMcpServerTest#instructionsShowAbsolutePathsOfDictionariesInPriorityOrder` — 辞書ファイルを絶対パスで示す
- C03: `PnamegenMcpServerTest#instructionsTellWhenNoDictionaryIsGiven` — 辞書がない場合の説明
- C04: `PnamegenMcpServerTest#listsToolsWithSchemasAndAnnotations` — ツールの一覧
- C05: `PnamegenMcpServerTest#resultConformsToTheOutputSchemaAndIsAlsoGivenAsText` — `convert_names`(1件)(パラメータ化テストの1ケース目)
- C06: `PnamegenMcpServerTest#resultConformsToTheOutputSchemaAndIsAlsoGivenAsText` — `convert_names`(未登録語・空文字列・内訳あり)(パラメータ化テストの2ケース目)
- C07: `PnamegenMcpServerTest#resultConformsToTheOutputSchemaAndIsAlsoGivenAsText` — `convert_names`(上限の200件)(パラメータ化テストの3ケース目)
- C08: `PnamegenMcpServerTest#resultConformsToTheOutputSchemaAndIsAlsoGivenAsText` — `convert_names`(上限の1,000文字)(パラメータ化テストの4ケース目)
- C09: `PnamegenMcpServerTest#resultConformsToTheOutputSchemaAndIsAlsoGivenAsText` — `lookup_terms`(一致あり・なし)(パラメータ化テストの5ケース目)
- C10: `PnamegenMcpServerTest#resultConformsToTheOutputSchemaAndIsAlsoGivenAsText` — `lookup_terms`(上限の100語・`limit` 100)(パラメータ化テストの6ケース目)
- C11: `PnamegenMcpServerTest#resultConformsToTheOutputSchemaAndIsAlsoGivenAsText` — `lookup_terms`(`limit` が `1.0`)(パラメータ化テストの7ケース目)
- C12: `PnamegenMcpServerTest#resultConformsToTheOutputSchemaAndIsAlsoGivenAsText` — `reload_dictionary`(パラメータ化テストの8ケース目)
- C13: `PnamegenMcpServerTest#toolCanBeCalledWithoutArguments` — `arguments`を省略した呼び出し
- C14: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `convert_names`: `names` なし(パラメータ化テストの1ケース目)
- C15: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `convert_names`: `names` が0件(パラメータ化テストの2ケース目)
- C16: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `convert_names`: `names` が配列でない(パラメータ化テストの3ケース目)
- C17: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `convert_names`: `names` が201件(パラメータ化テストの4ケース目)
- C18: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `convert_names`: 1,001文字の論理名(パラメータ化テストの5ケース目)
- C19: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `convert_names`: `caseStyle` が選択肢にない(大文字・小文字の違い)(パラメータ化テストの6ケース目)
- C20: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `convert_names`: 未定義の引数 `case`(パラメータ化テストの7ケース目)
- C21: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `lookup_terms`: 空文字列の語(パラメータ化テストの8ケース目)
- C22: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `lookup_terms`: `terms` が101件(パラメータ化テストの9ケース目)
- C23: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `lookup_terms`: `limit` が0(パラメータ化テストの10ケース目)
- C24: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `lookup_terms`: `limit` が101(パラメータ化テストの11ケース目)
- C25: `PnamegenMcpServerTest#invalidArgumentsAreReportedAsToolError` — `reload_dictionary`: 未定義の引数 `path`(パラメータ化テストの12ケース目)
- C26: `PnamegenMcpServerTest#failureOfReloadIsReportedAsToolErrorAndTheServerContinues` — 再読み込みの失敗をツールのエラーとして返し、動作を続ける
- C27: `PnamegenMcpServerTest#unknownToolIsReportedAsProtocolError` — 存在しないツールの呼び出し
- C28: `PnamegenMcpServerTest#clientCanFallBackToInitializeAfterDiscoverIsRejected` — 新旧両対応のクライアントが、従来の方式に切り替えて接続できる

## 3. 変換メモ・抜け漏れ/要確認事項
- 結果が出力スキーマに適合しない場合、MCP SDKはエラーを返す。そのため、結果がエラーでないことの確認が、適合の検証を兼ねる。
- 仕様: 2026-07-28版以降の方式(`initialize`を使わない)には対応しない。MCP SDKの新しいAPI(`io.modelcontextprotocol.modern`)は`initialize`を拒否し、旧来のクライアントが接続できなくなるため、従来のAPIを用いる。新旧両対応のクライアントは従来の方式に切り替える(Claude Code 2.1.358からの接続を手作業で確認した)。
- テストなし: JSONとして解釈できない入力を受け取った場合(MCP SDKの仕様により、通信を終了する)、複数の要求の並行処理。
- 同じJVMの中でパイプにより接続する。別プロセスとして起動した場合の標準入出力での通信は[McpServerCommand](McpServerCommand.md)で検証する。
