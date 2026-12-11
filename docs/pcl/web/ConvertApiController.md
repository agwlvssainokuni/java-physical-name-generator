# PCL: ConvertApiController

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/ConvertApiController.java`, `web/src/main/java/cherry/pnamegen/web/ConvertRequest.java`, `web/src/main/java/cherry/pnamegen/web/ConvertResponse.java`
- テストクラス: `web/src/test/java/cherry/pnamegen/web/ConvertApiControllerTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: JSON API `POST /api/convert`。リクエスト(`input`・`case`)をBean Validationで検証し、論理名を指定ケーススタイルの物理名に変換して`{"input","output"}`で返す。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前提・リクエスト]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `POST /api/convert`(Content-Type: application/json、CSRFトークンなし) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 辞書: `sample.properties`(顧客=customer、名=name) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[input]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 辞書登録語の組合せ「顧客名」 | ◯ |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2.2 | └ 1,000文字ちょうど(半角"a"×1000) |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 1,001文字(半角"a"×1001) |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 空文字 `""` |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 空白のみ `" "` |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ キー欠落 |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[case]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 有効トークン `kebab-case` | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-3.2 | └ 有効トークン `camelCase` |  | ◯ |  | ◯ | ◯ |  |  |  |
| IN | IN-3.3 | └ 不正トークン `bogus` |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.4 | └ キー欠落 |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.5 | └ 空文字・空白のみ |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[リクエストボディ形式]** |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ JSONとして解釈可能 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-4.2 | └ JSONとして不完全 `{"input":` |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.3 | └ 64KB超 |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[変換処理]** |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 変換中に`PhysicalNameConversionException`発生 |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[HTTPステータス]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 OK | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 400 Bad Request |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 413 Content Too Large |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 500 Internal Server Error |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[正常応答JSON]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `$.input` = 入力値そのまま(「顧客名」) | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ `$.output` = `customer-name` | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[エラー応答JSON(`$.error`)]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `$.error` が存在する(値は不問) |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.2 | └ `input: 必須項目です` |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ `input: 1000文字以内で入力してください` |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.4 | └ `case: ` + `CaseStyleTokenValidator.MESSAGE` |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.5 | └ `case: 必須項目です` |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.6 | └ `リクエストボディが不正です` |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ConvertApiControllerTest#convertsSuccessfully` — 正常変換(kebab-case)で200と`input`/`output`を返す
- C02: `ConvertApiControllerTest#acceptsInputUpToTheMaximumLength` — 上限1,000文字ちょうどは受理(200のみ確認)
- C03: `ConvertApiControllerTest#returns400ForMissingInput` — `input`が空文字で400、`error`が存在
- C04: `ConvertApiControllerTest#returns400ForBlankInputWithItsJsonName` — `input`が空白のみで400、JSON項目名付きメッセージ
- C05: `ConvertApiControllerTest#returns400ForTooLongInput` — 1,001文字で400、上限超過メッセージ
- C06: `ConvertApiControllerTest#returns400ForInvalidCase` — 不正トークンで400、`case: `+指定可能トークン一覧メッセージ
- C07: `ConvertApiControllerTest#returns400ForMissingCase` — `case`キー欠落で400、`case: 必須項目です`
- C08: `ConvertApiControllerTest#returns400ForMalformedJson` — 不完全なJSONで400、`リクエストボディが不正です`

## 3. 変換メモ・抜け漏れ/要確認事項
- 各`@Test`は単一の入力パターン・検証の組合せのため、1メソッド=1列とした(分割なし)。
- `returns400ForMissingInput`(C03)はメソッド名が「欠落」だが実際の入力は空文字`""`であり、`$.error`の値も検証していない。`input`キー自体の欠落(IN-2.6)はテスト未作成。[要確認: 空文字時のメッセージ`input: 必須項目です`を値まで検証すべきか]
- `case`の空文字・空白のみ(IN-3.5)はテスト未作成。`@NotBlank`と`@CaseStyleToken`の両方が違反となり、`GlobalApiExceptionHandler`は`getFieldErrors().findFirst()`を採用するため、どちらのメッセージが返るかは制約の評価順に依存する。[要確認: 期待するメッセージ]。`input`・`case`が同時に不正な場合の優先順位も同様に未テスト。
- 1,000文字の境界は半角英字のみで確認。`@Size`はUTF-16のコード単位で数えるため、サロゲートペア(絵文字等)を含む場合は見かけの文字数と異なる。[要確認: README「1,000文字」の数え方]
- IN-4.3/OU-1.3(64KB超→413)は`RequestBodySizeLimitFilter`(`RequestBodySizeLimitTest`)の分担。IN-5.1/OU-1.4(500)は`GlobalApiExceptionHandlerTest`の単体テストで確認されているが、APIを通した結合テストは未作成。
- 正常系は`kebab-case`の1種類のみで`$.output`を検証(C02は200のみ)。他のケーススタイルの変換結果はcoreモジュールの分担。`RequestBodySizeLimitTest#acceptsChunkedBodyWithinTheLimit`でも`camelCase`の正常応答(`customerName`)を実HTTP経由で確認している。
- 正常応答・エラー応答のContent-Type(application/json)はテストで未確認。
