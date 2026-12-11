# PCL: CaseFormatter

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/format/CaseFormatter.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/format/CaseFormatterTest.java`, `core/src/test/java/cherry/pnamegen/core/format/CaseFormatterPropertyTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C13)、DIFF_SYNC(C14〜C31を追加)
- 概要: 英単語列を小文字化したうえで、指定ケーススタイル(camelCase/CamelCase/snake_case/SNAKE_CASE/kebab-case/KEBAB-CASE)の物理名文字列に整形する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ケーススタイル]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `LOWER_CAMEL_CASE` | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ `UPPER_CAMEL_CASE` |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ `SNAKE_CASE` |  |  | ◯ |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ `SCREAMING_SNAKE_CASE` |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ `KEBAB_CASE` |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ `SCREAMING_KEBAB_CASE` |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-2 | **[単語列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 小文字2語(`["customer", "name"]`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 空リスト(`[]`) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 任意の英字(a-z/A-Z、大小混在)のみから成る空でない語を1〜5語 |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 大文字の語を含む(`["customer", "ID"]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ 数字のみの語を含む(`["order", "2", "item"]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[固定入力の整形結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `customerName` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `CustomerName` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `customer_name` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ `CUSTOMER_NAME` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ `customer-name` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ `CUSTOMER-NAME` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 空文字列`""` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[不変条件(プロパティ)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 結果が空でなく、先頭文字が大文字でない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 結果が空でなく、先頭文字が大文字 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ `SCREAMING_SNAKE_CASE`の結果 = `SNAKE_CASE`の結果の大文字化 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ `SCREAMING_KEBAB_CASE`の結果 = `KEBAB_CASE`の結果の大文字化 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 結果が`[a-z_]+`のみから成る |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 結果が`[a-z-]+`のみから成る |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[大文字・数字を含む語の整形結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `customerId` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ `CustomerId` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ `customer_id` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ `CUSTOMER_ID` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ `customer-id` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ `CUSTOMER-ID` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.7 | └ `order2Item` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.8 | └ `Order2Item` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.9 | └ `order_2_item` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.10 | └ `ORDER_2_ITEM` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.11 | └ `order-2-item` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.12 | └ `ORDER-2-ITEM` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `CaseFormatterTest#formatsLowerCamelCase` — camelCase整形
- C02: `CaseFormatterTest#formatsUpperCamelCase` — CamelCase整形
- C03: `CaseFormatterTest#formatsSnakeCase` — snake_case整形
- C04: `CaseFormatterTest#formatsScreamingSnakeCase` — SNAKE_CASE整形
- C05: `CaseFormatterTest#formatsKebabCase` — kebab-case整形
- C06: `CaseFormatterTest#formatsScreamingKebabCase` — KEBAB-CASE整形
- C07: `CaseFormatterTest#returnsEmptyStringForEmptyWordList` — 空リストは空文字列
- C08: `CaseFormatterPropertyTest#lowerCamelCaseNeverStartsWithUppercase`（@Property） — camelCaseは小文字始まり
- C09: `CaseFormatterPropertyTest#upperCamelCaseAlwaysStartsWithUppercase`（@Property） — CamelCaseは大文字始まり
- C10: `CaseFormatterPropertyTest#screamingSnakeCaseIsUppercaseOfSnakeCase`（@Property） — SNAKE_CASEはsnake_caseの大文字化
- C11: `CaseFormatterPropertyTest#screamingKebabCaseIsUppercaseOfKebabCase`（@Property） — KEBAB-CASEはkebab-caseの大文字化
- C12: `CaseFormatterPropertyTest#snakeCaseContainsOnlyLowercaseLettersAndUnderscore`（@Property） — snake_caseは小文字と`_`のみ
- C13: `CaseFormatterPropertyTest#kebabCaseContainsOnlyLowercaseLettersAndHyphen`（@Property） — kebab-caseは小文字と`-`のみ
- C14: `CaseFormatterTest#returnsEmptyStringForEmptyWordListInEveryStyle`（LOWER_CAMEL_CASE） — 空リストは空文字列
- C15: `CaseFormatterTest#returnsEmptyStringForEmptyWordListInEveryStyle`（UPPER_CAMEL_CASE） — 空リストは空文字列
- C16: `CaseFormatterTest#returnsEmptyStringForEmptyWordListInEveryStyle`（SNAKE_CASE） — 空リストは空文字列
- C17: `CaseFormatterTest#returnsEmptyStringForEmptyWordListInEveryStyle`（SCREAMING_SNAKE_CASE） — 空リストは空文字列
- C18: `CaseFormatterTest#returnsEmptyStringForEmptyWordListInEveryStyle`（KEBAB_CASE） — 空リストは空文字列
- C19: `CaseFormatterTest#returnsEmptyStringForEmptyWordListInEveryStyle`（SCREAMING_KEBAB_CASE） — 空リストは空文字列
- C20: `CaseFormatterTest#lowerCasesWordsContainingUpperCaseBeforeFormatting`（`LOWER_CAMEL_CASE, customerId`） — 大文字の語`ID`を小文字にしてから整形
- C21: `CaseFormatterTest#lowerCasesWordsContainingUpperCaseBeforeFormatting`（`UPPER_CAMEL_CASE, CustomerId`） — 大文字の語`ID`を小文字にしてから整形
- C22: `CaseFormatterTest#lowerCasesWordsContainingUpperCaseBeforeFormatting`（`SNAKE_CASE, customer_id`） — 大文字の語`ID`を小文字にしてから整形
- C23: `CaseFormatterTest#lowerCasesWordsContainingUpperCaseBeforeFormatting`（`SCREAMING_SNAKE_CASE, CUSTOMER_ID`） — 大文字の語`ID`を小文字にしてから整形
- C24: `CaseFormatterTest#lowerCasesWordsContainingUpperCaseBeforeFormatting`（`KEBAB_CASE, customer-id`） — 大文字の語`ID`を小文字にしてから整形
- C25: `CaseFormatterTest#lowerCasesWordsContainingUpperCaseBeforeFormatting`（`SCREAMING_KEBAB_CASE, CUSTOMER-ID`） — 大文字の語`ID`を小文字にしてから整形
- C26: `CaseFormatterTest#keepsDigitWordsAsIs`（`LOWER_CAMEL_CASE, order2Item`） — 数字の語をそのまま区切り・連結する
- C27: `CaseFormatterTest#keepsDigitWordsAsIs`（`UPPER_CAMEL_CASE, Order2Item`） — 数字の語をそのまま区切り・連結する
- C28: `CaseFormatterTest#keepsDigitWordsAsIs`（`SNAKE_CASE, order_2_item`） — 数字の語をそのまま区切り・連結する
- C29: `CaseFormatterTest#keepsDigitWordsAsIs`（`SCREAMING_SNAKE_CASE, ORDER_2_ITEM`） — 数字の語をそのまま区切り・連結する
- C30: `CaseFormatterTest#keepsDigitWordsAsIs`（`KEBAB_CASE, order-2-item`） — 数字の語をそのまま区切り・連結する
- C31: `CaseFormatterTest#keepsDigitWordsAsIs`（`SCREAMING_KEBAB_CASE, ORDER-2-ITEM`） — 数字の語をそのまま区切り・連結する

## 3. 変換メモ・抜け漏れ/要確認事項
- C08〜C13はjqwikの`@Property`によるプロパティベーステスト(入力はランダム生成、既定1000回試行)。生成ドメインは`@Size(min=1,max=5) List<@AlphaChars @NotEmpty String>`。
- 例示テスト(C01〜C06)の入力はすでに小文字の2語のみであり、大文字を含む入力の小文字化はプロパティテスト(C08〜C13)でのみ間接的に確認されている。1語のみの入力の例示テストはない。
- 今回追加したテストで解消: 全スタイルで空リストを与えるケース(C14〜C19。C14はC07と同一入力)、数字のみの語を含むケース(C26〜C31)。
- 未網羅: 空文字列の語を含むリスト(`capitalize`の空文字分岐)、非ASCII文字を含む語、`null`要素/`null`スタイルの扱いが未検証。
- 今回追加したテストで解消: 単語内の大文字(`ID`)をすべて小文字化してから整形する(`customerId`となり`customerID`とはならない)ことを全スタイルの例示テストで固定した(C20〜C25)。
- `@EnumSource`/`@CsvSource`の各値は独立した入力のため、追加3メソッドはいずれもケーススタイルごとに1列ずつ(各6列)に分割した。
- DIFF_SYNC(差分反映): 既存列C01〜C13は番号を維持し、追加3メソッドをC14〜C31として追加した。行はIN-2.4・IN-2.5・OU-3(OU-3.1〜OU-3.12)を追加した。
