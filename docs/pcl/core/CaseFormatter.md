# PCL: CaseFormatter

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/format/CaseFormatter.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/format/CaseFormatterTest.java`, `core/src/test/java/cherry/pnamegen/core/format/CaseFormatterPropertyTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: 英単語列を小文字化したうえで、指定ケーススタイル(camelCase/CamelCase/snake_case/SNAKE_CASE/kebab-case/KEBAB-CASE)の物理名文字列に整形する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ケーススタイル]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `LOWER_CAMEL_CASE` | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ `UPPER_CAMEL_CASE` |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ `SNAKE_CASE` |  |  | ◯ |  |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-1.4 | └ `SCREAMING_SNAKE_CASE` |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ `KEBAB_CASE` |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-1.6 | └ `SCREAMING_KEBAB_CASE` |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[単語列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 小文字2語(`["customer", "name"]`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 空リスト(`[]`) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 任意の英字(a-z/A-Z、大小混在)のみから成る空でない語を1〜5語 |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[固定入力の整形結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `customerName` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `CustomerName` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `customer_name` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ `CUSTOMER_NAME` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ `customer-name` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ `CUSTOMER-NAME` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 空文字列`""` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[不変条件(プロパティ)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 結果が空でなく、先頭文字が大文字でない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 結果が空でなく、先頭文字が大文字 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ `SCREAMING_SNAKE_CASE`の結果 = `SNAKE_CASE`の結果の大文字化 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ `SCREAMING_KEBAB_CASE`の結果 = `KEBAB_CASE`の結果の大文字化 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.5 | └ 結果が`[a-z_]+`のみから成る |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.6 | └ 結果が`[a-z-]+`のみから成る |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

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

## 3. 変換メモ・抜け漏れ/要確認事項
- C08〜C13はjqwikの`@Property`によるプロパティベーステスト(入力はランダム生成、既定1000回試行)。生成ドメインは`@Size(min=1,max=5) List<@AlphaChars @NotEmpty String>`。
- 例示テスト(C01〜C06)の入力はすでに小文字の2語のみであり、大文字を含む入力の小文字化はプロパティテスト(C08〜C13)でのみ間接的に確認されている。1語のみの入力の例示テストはない。
- 未網羅: LOWER_CAMEL_CASE以外のスタイルで空リストを与えるケース(C07はLOWER_CAMEL_CASEのみ)、空文字列の語を含むリスト(`capitalize`の空文字分岐)、数字や非ASCII文字を含む語、`null`要素/`null`スタイルの扱いが未検証。
- [要確認: 単語内の大文字(例: `ID`、`URL`)をすべて小文字化してから整形する仕様(`customerId`となり`customerID`とはならない)であることを確認する例示テストがない]
