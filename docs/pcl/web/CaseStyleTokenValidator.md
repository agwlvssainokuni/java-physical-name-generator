# PCL: CaseStyleTokenValidator

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/CaseStyleTokenValidator.java`, `web/src/main/java/cherry/pnamegen/web/CaseStyleToken.java`
- テストクラス: `web/src/test/java/cherry/pnamegen/web/CaseStyleTokenValidatorTest.java`
- モード: DIFF_SYNC(差分反映)
- 概要: `@CaseStyleToken`のBean Validation実装。文字列が`CaseStyle`のトークンのいずれかであれば有効(未入力(`null`・空文字・空白のみ)は有効とし、必須チェック`@NotBlank`に委ねる)とし、不正な場合は指定可能なトークン一覧を示す固定メッセージで違反を報告する(入力値はメッセージに埋め込まない)。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検証方法]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `ConvertRequest("顧客名", 値)`をBean Validation(既定の`Validator`)で検証 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ |
| IN | IN-1.2 | └ `@CaseStyleToken`のみを付けたテスト用レコード`TokenOnly(値)`をBean Validation(既定の`Validator`)で検証(他の制約と切り分け) |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-2 | **[トークン値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 有効トークン |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.1 | └ `camelCase` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.2 | └ `CamelCase` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.3 | └ `snake_case` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.4 | └ `SNAKE_CASE` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.5 | └ `kebab-case` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.6 | └ `KEBAB-CASE` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 不正トークン |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.1 | └ 未知の文字列`bogus` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2.2 | └ 式言語を含む文字列`${1+1}` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2.3 | └ 大文字小文字のみ異なる文字列(例: `camelcase`) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2.4 | └ [仕様変更] 空文字・空白のみ(旧仕様: 不正トークンとして違反。現在は未入力として有効とし、必須チェックに委ねる → IN-2.4) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.4.1 | 　　└ [仕様変更] 空文字 `""`(→ IN-2.4.1) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.4.2 | 　　└ [仕様変更] 空白のみ `"  "`(半角空白2文字)(→ IN-2.4.2) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ `null` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 未入力(空文字・空白のみ。`@CaseStyleToken`では有効とし、必須チェック`@NotBlank`に委ねる) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.1 | 　　└ 空文字 `""` |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-2.4.2 | 　　└ 空白のみ `"  "`(半角空白2文字) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| OU | OU-1 | **[検証結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 違反なし | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ 違反がちょうど1件 |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  | ◯ | ◯ |
| OU | OU-2 | **[違反メッセージ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `CaseStyleTokenValidator.MESSAGE`と一致(既定メッセージは出力しない) |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ `MESSAGE`に`camelCase/CamelCase/snake_case/SNAKE_CASE/kebab-case/KEBAB-CASE`を含む |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 入力値が式として評価・埋め込みされない(`${`を含まない) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ `@NotBlank`のメッセージ`必須項目です`のみ(`MESSAGE`は報告されない) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `camelCase`） — 有効トークンを受理
- C02: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `CamelCase`） — 有効トークンを受理
- C03: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `snake_case`） — 有効トークンを受理
- C04: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `SNAKE_CASE`） — 有効トークンを受理
- C05: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `kebab-case`） — 有効トークンを受理
- C06: `CaseStyleTokenValidatorTest#acceptsEveryCaseStyleToken`（`@ValueSource`: `KEBAB-CASE`） — 有効トークンを受理
- C07: `CaseStyleTokenValidatorTest#rejectsUnknownTokenWithListOfValidTokens` — 未知のトークンを1件の違反として、トークン一覧付きメッセージで拒否
- C08: `CaseStyleTokenValidatorTest#doesNotEvaluateUserInputAsMessageExpression` — 式言語を含む文字列を1件の違反として拒否し、入力値を式として評価しない(式言語インジェクションの防止)
- C09: `CaseStyleTokenValidatorTest#acceptsNull` — `@CaseStyleToken`単体では`null`を有効とする
- C10: `CaseStyleTokenValidatorTest#rejectsTokenDifferingOnlyInLetterCase` — 大文字小文字のみ異なる`camelcase`を1件の違反として拒否
- C11: `CaseStyleTokenValidatorTest#acceptsEmptyOrBlankTokenLeavingItToTheRequiredCheck`（`@ValueSource`: `""`） — `@CaseStyleToken`単体では空文字を有効とする(必須チェックに委ねる)
- C12: `CaseStyleTokenValidatorTest#acceptsEmptyOrBlankTokenLeavingItToTheRequiredCheck`（`@ValueSource`: `"  "`） — `@CaseStyleToken`単体では空白のみを有効とする(必須チェックに委ねる)
- C13: `CaseStyleTokenValidatorTest#blankCaseOfRequestIsReportedOnlyAsRequired`（`@ValueSource`: `""`） — `ConvertRequest`の`case`が空文字の場合、違反は`必須項目です`の1件のみ
- C14: `CaseStyleTokenValidatorTest#blankCaseOfRequestIsReportedOnlyAsRequired`（`@ValueSource`: `"  "`） — `ConvertRequest`の`case`が空白のみの場合、違反は`必須項目です`の1件のみ

## 3. 変換メモ・抜け漏れ/要確認事項
- `@ParameterizedTest`の`@ValueSource`6値を、それぞれ独立した入力パターンとしてC01〜C06に分割した。
- OU-2.2は入力に依存しない定数`MESSAGE`自体の内容の確認(C07内で実施)。
- C08は違反件数を検証していない(`iterator().next()`で1件以上を前提とする)。違反が1件であることも確認すべきかが未決だった。
  - → 解消: テストに`assertEquals(1, violations.size())`を追加し、違反がちょうど1件であることを確認するようにした(C08のOU-1.2に◯を追加)。
- `CaseStyle.fromToken`は大文字小文字を区別する(`equals`)ため、`camelcase`等は不正となる(IN-2.2.3)。今回追加したテストで解消(C10)。
- `null`を有効とする分岐(IN-2.3)、空文字・空白のみ(IN-2.2.4)は、`ConvertRequest`経由では`@NotBlank`が同時に違反し切り分けができないため、`@CaseStyleToken`のみを付けたテスト用レコード`TokenOnly`(IN-1.2)で検証するテストを追加して解消(C09、C11、C12)。
  - → 仕様変更: 空文字・空白のみは「未入力」として`@CaseStyleToken`では有効とし、必須チェック`@NotBlank`に委ねることにした(`isValid`は`null`・空・空白のみを有効とする)。旧仕様(不正トークンとして違反)の行IN-2.2.4〜IN-2.2.4.2は「[仕様変更]」として◯を外して残し、新しい振る舞いを行IN-2.4〜IN-2.4.2・OU-2.4として追加した。
- `ConvertFormModel.caseToken`での利用(フォーム)は`ConvertFormControllerTest`、`ConvertRequest`経由のAPIでのメッセージ(`case: `付き)は`ConvertApiControllerTest#returns400ForInvalidCase`の分担。
- DIFF_SYNC(差分反映): 列C09(`acceptsNull`)、C10(`rejectsTokenDifferingOnlyInLetterCase`)、C11/C12(`rejectsEmptyOrBlankToken`の`@ValueSource`2値を独立した入力パターンとして分割)を追加。行IN-1.2(`TokenOnly`での検証)、IN-2.2.4.1/IN-2.2.4.2(空文字/空白のみ)を追加した(IN-2.2.4は見出しとして残した)。
- 意図的にテストしない項目: `ConvertRequest`の`case`が空文字・空白のみの場合に`@NotBlank`と`@CaseStyleToken`のどちらのメッセージが返るか(両方の制約が違反し、評価順に依存する。期待するメッセージが仕様で未定のため)。
  - → 仕様を決定し実装(今回のテストで検証): 未入力は`@CaseStyleToken`では有効とするため、違反は`@NotBlank`の`必須項目です`の1件のみとなり、評価順に依存しない(C13、C14)。
  - → 解消: 必須項目のメッセージ`必須項目です`とすることで決定済みであり、列C13/C14(行IN-2.4.1/IN-2.4.2 → OU-1.2・OU-2.4)で検証済み。未決の事項は残っていない。
- DIFF_SYNC(差分反映): テスト`rejectsEmptyOrBlankToken`(空・空白のみを違反とする)が`acceptsEmptyOrBlankTokenLeavingItToTheRequiredCheck`(同じ`@ValueSource`2値・同じ`TokenOnly`での検証で、違反なしを確認)に置き換えられたため、列C11/C12を置換後のテストの各値へ対応付け直し、◯をOU-1.2・OU-2.1からOU-1.1へ移した(IN側はIN-2.2.4.x → IN-2.4.x)。新規テスト`blankCaseOfRequestIsReportedOnlyAsRequired`の`@ValueSource`2値を列C13/C14として追加。行IN-2.4〜IN-2.4.2・OU-2.4を追加し、IN-2.2.4〜IN-2.2.4.2を「[仕様変更]」とした(行の削除・既存列の振り直しなし)。
- DIFF_SYNC(差分反映): `doesNotEvaluateUserInputAsMessageExpression`に違反件数の検証(1件)が追加されたため、列C08のOU-1.2に◯を追加し、対応表の説明を更新した。空の`case`のメッセージに関する古い要確認の記載は、決定済み(`必須項目です`、C13/C14)として解消を明記した(行・列の追加なし)。
