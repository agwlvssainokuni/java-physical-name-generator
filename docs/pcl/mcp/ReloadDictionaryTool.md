# PCL: ReloadDictionaryTool

- 対象クラス: `mcp/src/main/java/cherry/pnamegen/mcp/ReloadDictionaryTool.java`
- 関連クラス: `mcp/src/main/java/cherry/pnamegen/mcp/DictionaryStore.java`、`mcp/src/main/java/cherry/pnamegen/mcp/ErrorMessages.java`
- テストクラス: `mcp/src/test/java/cherry/pnamegen/mcp/ReloadDictionaryToolTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C05)
- 概要: MCPのツール`reload_dictionary`と、辞書ファイル・変換器を保持する`DictionaryStore`。すべての辞書ファイルを読み直し、変換と検索の両方に反映する。失敗した場合は以前の内容を保持する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[辞書の指定]** |  |  |  |  |  |
| IN | IN-1.1 | └ `first.properties`(`顧客=customer`)、`second.csv`(`顧客,client` / `名,name`)の順 | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ なし |  |  |  |  | ◯ |
| IN | IN-2 | **[読み直す前の変更]** |  |  |  |  |  |
| IN | IN-2.1 | └ 1つ目に正しい1行を追加 | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 1つ目に正しい1行と、区切り文字のない1行を追加 |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 1つ目を書き換え、2つ目を削除 |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 1つ目をShift_JISで保存(UTF-8として不正) |  |  |  | ◯ |  |
| IN | IN-2.5 | └ なし |  |  |  |  | ◯ |
| OU | OU-1 | **[変換・検索への反映]** |  |  |  |  |  |
| OU | OU-1.1 | └ 読み直す前は、変換・検索とも以前の内容のまま | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 読み直した後は、変換・検索とも変更後の内容になる | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 先に指定した辞書が優先される |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 失敗した場合は、変換・検索とも以前の内容のまま(正しく読める辞書の変更も反映しない) |  |  | ◯ |  |  |
| OU | OU-1.5 | └ 失敗した場合は、変換は以前の内容のまま |  |  |  | ◯ |  |
| OU | OU-2 | **[応答(dictionaries)]** |  |  |  |  |  |
| OU | OU-2.1 | └ 優先順に、パス・件数・読み直す前の件数を返す(形式の誤った行は数えない) |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 空の配列 |  |  |  |  | ◯ |
| OU | OU-3 | **[例外]** |  |  |  |  |  |
| OU | OU-3.1 | └ `PhysicalNameConversionException`。以前の辞書を使い続けること、対象のファイル、原因(`NoSuchFileException`)を示す |  |  | ◯ |  |  |
| OU | OU-3.2 | └ `PhysicalNameConversionException`。以前の辞書を使い続けること、対象のファイル、行番号(2行目)を示す |  |  |  | ◯ |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ReloadDictionaryToolTest#editedFileIsReflectedInConversionAndLookupOnlyAfterReload` — 編集した内容は、再読み込みの後にのみ変換と検索に反映される
- C02: `ReloadDictionaryToolTest#reportsEntryCountsBeforeAndAfterForEachDictionaryInPriorityOrder` — 辞書ごとに前後の件数を返す
- C03: `ReloadDictionaryToolTest#missingFileIsReportedAndPreviousDictionaryIsKept` — ファイルがない場合は失敗し、以前の辞書を保持する
- C04: `ReloadDictionaryToolTest#fileInAnotherEncodingIsReportedWithTheLineNumber` — UTF-8以外の文字コードの場合は行番号を示して失敗する
- C05: `ReloadDictionaryToolTest#returnsNoDictionariesWhenNoneIsGiven` — 辞書を指定していない場合

## 3. 変換メモ・抜け漏れ/要確認事項
- テストなし: 再読み込みと変換を並行して実行した場合のアトミック性(辞書の内容と変換器を1つのスナップショットとして差し替えることで担保する。決定的に再現できないため)。
- 例外がツールのエラーとしてクライアントに示されること、その後もサーバが動作し続けることは[PnamegenMcpServer](PnamegenMcpServer.md)で検証する。起動時の読み込みの失敗は[McpServerCommand](McpServerCommand.md)で検証する。
