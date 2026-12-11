# PCL: CaseStyle

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/CaseStyle.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/CaseStyleTest.java`, `core/src/test/java/cherry/pnamegen/core/CaseStylePropertyTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C16)、DIFF_SYNC(C17〜C19を追加)、DIFF_SYNC(要確認事項の解消。列の追加なし)
- 概要: 生成する物理名のケーススタイルを表すenum。要件定義書の表記に合わせたトークン文字列を持ち、トークン(大文字小文字を区別)から定数への解決(`fromToken`)を提供する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[fromTokenに渡すトークン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ **[正規トークン(リテラル)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.1 |  └ `"camelCase"` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.2 |  └ `"CamelCase"` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.3 |  └ `"snake_case"` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.4 |  └ `"SNAKE_CASE"` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.5 |  └ `"kebab-case"` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.6 |  └ `"KEBAB-CASE"` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ **[各定数の`token()`の戻り値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.1 |  └ `LOWER_CAMEL_CASE.token()` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.2 |  └ `UPPER_CAMEL_CASE.token()` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.3 |  └ `SNAKE_CASE.token()` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.4 |  └ `SCREAMING_SNAKE_CASE.token()` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.5 |  └ `KEBAB_CASE.token()` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2.6 |  └ `SCREAMING_KEBAB_CASE.token()` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ **[不正トークン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3.1 |  └ 未知の文字列(`"not-a-case"`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3.2 |  └ 正規トークンと大文字小文字のみ異なる(`"CAMELCASE"`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3.3 |  └ enum定数名(`"LOWER_CAMEL_CASE"`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3.4 |  └ 任意の文字列(正規トークンに一致するものは検証対象外) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.3.5 |  └ 先頭に空白のある正規トークン(`" camelCase"`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.3.6 |  └ 末尾に空白のある正規トークン(`"camelCase "`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.3.7 |  └ 空文字列(`""`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[fromTokenの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `Optional.of(LOWER_CAMEL_CASE)` | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `Optional.of(UPPER_CAMEL_CASE)` |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `Optional.of(SNAKE_CASE)` |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ `Optional.of(SCREAMING_SNAKE_CASE)` |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ `Optional.of(KEBAB_CASE)` |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ `Optional.of(SCREAMING_KEBAB_CASE)` |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ `Optional.empty()` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `CaseStyleTest#resolvesAllSixTokens`（`camelCase, LOWER_CAMEL_CASE`） — トークン`camelCase`の解決
- C02: `CaseStyleTest#resolvesAllSixTokens`（`CamelCase, UPPER_CAMEL_CASE`） — トークン`CamelCase`の解決
- C03: `CaseStyleTest#resolvesAllSixTokens`（`snake_case, SNAKE_CASE`） — トークン`snake_case`の解決
- C04: `CaseStyleTest#resolvesAllSixTokens`（`SNAKE_CASE, SCREAMING_SNAKE_CASE`） — トークン`SNAKE_CASE`の解決
- C05: `CaseStyleTest#resolvesAllSixTokens`（`kebab-case, KEBAB_CASE`） — トークン`kebab-case`の解決
- C06: `CaseStyleTest#resolvesAllSixTokens`（`KEBAB-CASE, SCREAMING_KEBAB_CASE`） — トークン`KEBAB-CASE`の解決
- C07: `CaseStyleTest#tokenRoundTripsThroughFromToken`（`LOWER_CAMEL_CASE`） — `token()`→`fromToken`の往復
- C08: `CaseStyleTest#tokenRoundTripsThroughFromToken`（`UPPER_CAMEL_CASE`） — `token()`→`fromToken`の往復
- C09: `CaseStyleTest#tokenRoundTripsThroughFromToken`（`SNAKE_CASE`） — `token()`→`fromToken`の往復
- C10: `CaseStyleTest#tokenRoundTripsThroughFromToken`（`SCREAMING_SNAKE_CASE`） — `token()`→`fromToken`の往復
- C11: `CaseStyleTest#tokenRoundTripsThroughFromToken`（`KEBAB_CASE`） — `token()`→`fromToken`の往復
- C12: `CaseStyleTest#tokenRoundTripsThroughFromToken`（`SCREAMING_KEBAB_CASE`） — `token()`→`fromToken`の往復
- C13: `CaseStyleTest#returnsEmptyForUnknownToken`（`"not-a-case"`） — 未知トークンは空
- C14: `CaseStyleTest#returnsEmptyForUnknownToken`（`"CAMELCASE"`） — 大文字小文字を区別する
- C15: `CaseStyleTest#returnsEmptyForUnknownToken`（`"LOWER_CAMEL_CASE"`） — enum定数名では解決しない
- C16: `CaseStylePropertyTest#unknownTokensResolveToEmpty`（@Property） — 正規トークン以外の任意文字列は空
- C17: `CaseStyleTest#returnsEmptyForTokenWithSurroundingSpacesOrEmptyToken`（`" camelCase"`） — 先頭の空白は除去せず空
- C18: `CaseStyleTest#returnsEmptyForTokenWithSurroundingSpacesOrEmptyToken`（`"camelCase "`） — 末尾の空白は除去せず空
- C19: `CaseStyleTest#returnsEmptyForTokenWithSurroundingSpacesOrEmptyToken`（`""`） — 空文字列は空

## 3. 変換メモ・抜け漏れ/要確認事項
- `@CsvSource`の各行(C01〜C06)、`@EnumSource`の各定数(C07〜C12)を1列ずつに分割した。`returnsEmptyForUnknownToken`は入力の異なる3つのassertを3列(C13〜C15)に分割した。
- C16はjqwikの`@Property`によるプロパティベーステスト(任意の`String`をランダム生成、既定1000回試行)。生成値が正規トークンに一致した場合は検証せずに早期returnする。
- C01〜C06はトークン文字列から定数への対応を固定値で確認しており、`token()`の戻り値自体は間接的に確認されている(C07〜C12は往復性のみで、トークンの具体値は検証しない)。
- 今回追加したテストで解消: 前後空白付きトークン(C17・C18)、空文字列(C19)。
- `fromToken(null)`(実装上は`equals(null)`で空を返す)の例示テストがない。→ 解消(仕様の明確化): `null`は契約上許可しない入力である。パッケージが`@NullMarked`でありNullAwayによりコンパイル時に検査されるため、テスト対象外とする。`CaseStyle#fromToken`のJavadoc(`@param token`)に明記された。前後の空白を除去しないこと(C17・C18)も同Javadocに明記された。
- DIFF_SYNC(差分反映): 既存列C01〜C16は番号を維持し、追加1メソッドの3つのassertをC17〜C19として3列に分割した。行はIN-1.3.5〜IN-1.3.7を追加した。
- DIFF_SYNC(差分反映): 列・行の追加なし(テストの変更なし)。`CaseStyle#fromToken`のJavadoc追記を反映し、要確認事項(`null`入力時の仕様)を解消として記載した。
