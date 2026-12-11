# PCL: CaseStyleTokenValidator

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/CaseStyleTokenValidator.java`, `web/src/main/java/cherry/pnamegen/web/CaseStyleToken.java`
- テストクラス: `web/src/test/java/cherry/pnamegen/web/CaseStyleTokenValidatorTest.java`
- モード: DIFF_SYNC(差分反映)
- 概要: `@CaseStyleToken`のBean Validation実装。文字列が`CaseStyle`のトークンのいずれかであれば有効(`null`は有効)とし、不正な場合は指定可能なトークン一覧を示す固定メッセージで違反を報告する(入力値はメッセージに埋め込まない)。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検証方法]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `ConvertRequest("顧客名", 値)`をBean Validation(既定の`Validator`)で検証 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ `@CaseStyleToken`のみを付けたテスト用レコード`TokenOnly(値)`をBean Validation(既定の`Validator`)で検証(他の制約と切り分け) |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[トークン値]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 有効トークン |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.1 | └ `camelCase` | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.2 | └ `CamelCase` |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.3 | └ `snake_case` |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.4 | └ `SNAKE_CASE` |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.1.5 | └ `kebab-case` |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.1.6 | └ `KEBAB-CASE` |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ 不正トークン |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.1 | └ 未知の文字列`bogus` |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2.2 | └ 式言語を含む文字列`${1+1}` |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2.3 | └ 大文字小文字のみ異なる文字列(例: `camelcase`) |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2.4 | └ 空文字・空白のみ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.4.1 | 　　└ 空文字 `""` |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.2.4.2 | 　　└ 空白のみ `"  "`(半角空白2文字) |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.3 | └ `null` |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[検証結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 違反なし | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 違反がちょうど1件 |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ |
| OU | OU-2 | **[違反メッセージ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `CaseStyleTokenValidator.MESSAGE`と一致(既定メッセージは出力しない) |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| OU | OU-2.2 | └ `MESSAGE`に`camelCase/CamelCase/snake_case/SNAKE_CASE/kebab-case/KEBAB-CASE`を含む |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 入力値が式として評価・埋め込みされない(`${`を含まない) |  |  |  |  |  |  |  | ◯ |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `camelCase`） — 有効トークンを受理
- C02: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `CamelCase`） — 有効トークンを受理
- C03: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `snake_case`） — 有効トークンを受理
- C04: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `SNAKE_CASE`） — 有効トークンを受理
- C05: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `kebab-case`） — 有効トークンを受理
- C06: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `KEBAB-CASE`） — 有効トークンを受理
- C07: `CaseStyleTokenValidatorTest#rejectsUnknownTokenWithListOfValidTokens` — 未知のトークンを1件の違反として、トークン一覧付きメッセージで拒否
- C08: `CaseStyleTokenValidatorTest#doesNotEvaluateUserInputAsMessageExpression` — 式言語インジェクションの防止
- C09: `CaseStyleTokenValidatorTest#acceptsNull` — `@CaseStyleToken`単体では`null`を有効とする
- C10: `CaseStyleTokenValidatorTest#rejectsTokenDifferingOnlyInLetterCase` — 大文字小文字のみ異なる`camelcase`を1件の違反として拒否
- C11: `CaseStyleTokenValidatorTest#rejectsEmptyOrBlankToken`（`@ValueSource`: `""`） — 空文字を1件の違反として拒否
- C12: `CaseStyleTokenValidatorTest#rejectsEmptyOrBlankToken`（`@ValueSource`: `"  "`） — 空白のみを1件の違反として拒否

## 3. 変換メモ・抜け漏れ/要確認事項
- `@ParameterizedTest`の`@ValueSource`6値を、それぞれ独立した入力パターンとしてC01〜C06に分割した。
- OU-2.2は入力に依存しない定数`MESSAGE`自体の内容の確認(C07内で実施)。
- C08は違反件数を検証していない(`iterator().next()`で1件以上を前提とする)。[要確認: 違反が1件であることも確認すべきか]
- `CaseStyle.fromToken`は大文字小文字を区別する(`equals`)ため、`camelcase`等は不正となる(IN-2.2.3)。今回追加したテストで解消(C10)。
- `null`を有効とする分岐(IN-2.3)、空文字・空白のみ(IN-2.2.4)は、`ConvertRequest`経由では`@NotBlank`が同時に違反し切り分けができないため、`@CaseStyleToken`のみを付けたテスト用レコード`TokenOnly`(IN-1.2)で検証するテストを追加して解消(C09、C11、C12)。
- `ConvertFormModel.caseToken`での利用(フォーム)は`ConvertFormControllerTest`、`ConvertRequest`経由のAPIでのメッセージ(`case: `付き)は`ConvertApiControllerTest#returns400ForInvalidCase`の分担。
- DIFF_SYNC(差分反映): 列C09(`acceptsNull`)、C10(`rejectsTokenDifferingOnlyInLetterCase`)、C11/C12(`rejectsEmptyOrBlankToken`の`@ValueSource`2値を独立した入力パターンとして分割)を追加。行IN-1.2(`TokenOnly`での検証)、IN-2.2.4.1/IN-2.2.4.2(空文字/空白のみ)を追加した(IN-2.2.4は見出しとして残した)。
- 意図的にテストしない項目: `ConvertRequest`の`case`が空文字・空白のみの場合に`@NotBlank`と`@CaseStyleToken`のどちらのメッセージが返るか(両方の制約が違反し、評価順に依存する。期待するメッセージが仕様で未定のため。[要確認])。
