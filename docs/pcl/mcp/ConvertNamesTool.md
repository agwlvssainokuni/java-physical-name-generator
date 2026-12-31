# PCL: ConvertNamesTool

- 対象クラス: `mcp/src/main/java/cherry/pnamegen/mcp/ConvertNamesTool.java`
- テストクラス: `mcp/src/test/java/cherry/pnamegen/mcp/ConvertNamesToolTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C14)
- 概要: MCPのツール`convert_names`。論理名の配列を一括で物理名に変換し、論理名ごと・全体での未登録語(辞書になくローマ字にした語)とあわせて返す。`includeParts`を指定した場合は、変換の内訳も返す。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[論理名(names)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `顧客名` / `予定日` / `顧客名`(すべて辞書の語。重複を含む) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `解約予定日` / `顧客名` / `時間帯` / `解約時間`(未登録語 `解約`・`帯` を含む) |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `顧客名` の1件 |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.4 | └ `解約予定日ID`(未登録語・辞書の複数語の訳・英数字を含む) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 空文字列 / 記号のみ(`・`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[ケーススタイル(caseStyle)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 省略 | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ `camelCase` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ `CamelCase` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ `snake_case` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ `SNAKE_CASE` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ `kebab-case` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.7 | └ `KEBAB-CASE` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[内訳の要否(includeParts)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 省略 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-3.2 | └ `false` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.3 | └ `true` |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-4 | **[ツールの定義]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `definition()` の入力スキーマ・注釈 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[物理名(output)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 入力と同じ順序・同じ件数で `customerName` / `scheduledDate` / `customerName` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `customerName` |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `CustomerName` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ `customer_name` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ `CUSTOMER_NAME` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ `customer-name` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.7 | └ `CUSTOMER-NAME` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.8 | └ 空文字列 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[応答のケーススタイル(caseStyle)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 既定値の `camelCase` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 指定した値 |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3 | **[未登録語(unregisteredTerms)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 論理名ごとに `[解約]` / `[]` / `[帯]` / `[解約]` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 全体では出現順・重複なしの `[解約, 帯]` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 論理名ごと・全体とも空の配列 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[内訳(parts)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 応答に含まれない(`input` / `output` / `unregisteredTerms` のみ) |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-4.2 | └ `解約`=ROMAJI、`予定日`=DICTIONARY(2語)、`ID`=ALPHANUMERIC の順 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.3 | └ 空の配列 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5 | **[ツールの定義]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 入力スキーマの `caseStyle` の選択肢が `CaseStyle` の全トークンと一致する |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-5.2 | └ `readOnlyHint` が `true` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ConvertNamesToolTest#convertsAllNamesInOrder` — 複数の論理名を入力順に変換する(重複もそのまま返す)
- C02: `ConvertNamesToolTest#reportsUnregisteredTermsOfEachNameAndOfAllNamesWithoutDuplicates` — 未登録語を論理名ごとと全体(重複なし)で返す
- C03: `ConvertNamesToolTest#caseStyleDefaultsToCamelCase` — `caseStyle`省略時はcamelCase
- C04: `ConvertNamesToolTest#convertsToTheSpecifiedCaseStyle` — `camelCase`を指定(パラメータ化テストの1ケース目)
- C05: `ConvertNamesToolTest#convertsToTheSpecifiedCaseStyle` — `CamelCase`を指定(パラメータ化テストの2ケース目)
- C06: `ConvertNamesToolTest#convertsToTheSpecifiedCaseStyle` — `snake_case`を指定(パラメータ化テストの3ケース目)
- C07: `ConvertNamesToolTest#convertsToTheSpecifiedCaseStyle` — `SNAKE_CASE`を指定(パラメータ化テストの4ケース目)
- C08: `ConvertNamesToolTest#convertsToTheSpecifiedCaseStyle` — `kebab-case`を指定(パラメータ化テストの5ケース目)
- C09: `ConvertNamesToolTest#convertsToTheSpecifiedCaseStyle` — `KEBAB-CASE`を指定(パラメータ化テストの6ケース目)
- C10: `ConvertNamesToolTest#partsAreOmittedUnlessRequested` — `includeParts`省略時は内訳を含めない
- C11: `ConvertNamesToolTest#partsAreOmittedUnlessRequested` — `includeParts`が`false`の場合は内訳を含めない
- C12: `ConvertNamesToolTest#partsShowWordsAndOriginOfEachPart` — 内訳に各部分の表記・単語・由来を示す
- C13: `ConvertNamesToolTest#nameWithoutWordsIsConvertedToEmptyString` — 単語が得られない論理名は空文字列になる
- C14: `ConvertNamesToolTest#inputSchemaListsAllCaseStyles` — 入力スキーマの選択肢は`CaseStyle`と一致する

## 3. 変換メモ・抜け漏れ/要確認事項
- 引数の検証(必須・件数・文字数・選択肢・未定義の引数)は、入力スキーマに基づいてMCP SDKが行う。[PnamegenMcpServer](PnamegenMcpServer.md)で検証する。
- 変換そのもの(語の区切り、ローマ字、未登録語の判定)はcoreの[PhysicalNameConverter](../core/PhysicalNameConverter.md)で検証する。
