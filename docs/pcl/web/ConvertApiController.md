# PCL: ConvertApiController

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/ConvertApiController.java`, `web/src/main/java/cherry/pnamegen/web/ConvertRequest.java`, `web/src/main/java/cherry/pnamegen/web/ConvertResponse.java`
- テストクラス: `web/src/test/java/cherry/pnamegen/web/ConvertApiControllerTest.java`
- モード: DIFF_SYNC(差分反映)
- 概要: JSON API `POST /api/convert`。リクエスト(`input`・`case`)をBean Validationで検証し、論理名を指定ケーススタイルの物理名に変換して`{"input","output"}`で返す。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前提・リクエスト]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `POST /api/convert`(Content-Type: application/json、CSRFトークンなし) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-1.2 | └ 辞書: `sample.properties`(顧客=customer、名=name) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ `GET /api/convert`(ボディなし、POST以外のメソッド) |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[input]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 辞書登録語の組合せ「顧客名」 | ◯ |  |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ |
| IN | IN-2.2 | └ 1,000文字ちょうど(半角"a"×1000) |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 1,001文字(半角"a"×1001) |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 空文字 `""` |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 空白のみ `" "` |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ キー欠落 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[case]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 有効トークン `kebab-case` | ◯ |  | ◯ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 有効トークン `camelCase` |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 不正トークン `bogus` |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ キー欠落 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.5 | └ 空文字・空白のみ(未入力として扱い、必須チェックのみが違反となる) |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5.1 | 　　└ 空文字 `""` |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.5.2 | 　　└ 空白のみ `"  "`(半角空白2文字) |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[リクエストボディ形式]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ JSONとして解釈可能 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |
| IN | IN-4.2 | └ JSONとして不完全 `{"input":` |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.3 | └ 64KB超 |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[変換処理]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 変換中に`PhysicalNameConversionException`発生 |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[HTTPステータス]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 OK | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 400 Bad Request |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| OU | OU-1.3 | └ 413 Content Too Large |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 500 Internal Server Error |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 405 Method Not Allowed |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[正常応答JSON]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `$.input` = 入力値そのまま(「顧客名」) | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ `$.output` = `customer-name` | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[エラー応答JSON(`$.error`)]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `$.error` が存在する(値は不問) |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ `input: 必須項目です` |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ `input: 1000文字以内で入力してください` |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ `case: ` + `CaseStyleTokenValidator.MESSAGE` |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.5 | └ `case: 必須項目です` |  |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |
| OU | OU-3.6 | └ `リクエストボディが不正です` |  |  |  |  |  |  |  | ◯ |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ConvertApiControllerTest#convertsSuccessfully` — 正常変換(kebab-case)で200と`input`/`output`を返す
- C02: `ConvertApiControllerTest#acceptsInputUpToTheMaximumLength` — 上限1,000文字ちょうどは受理(200のみ確認)
- C03: `ConvertApiControllerTest#returns400ForMissingInput` — `input`が空文字で400、`error`が存在
- C04: `ConvertApiControllerTest#returns400ForBlankInputWithItsJsonName` — `input`が空白のみで400、JSON項目名付きメッセージ
- C05: `ConvertApiControllerTest#returns400ForTooLongInput` — 1,001文字で400、上限超過メッセージ
- C06: `ConvertApiControllerTest#returns400ForInvalidCase` — 不正トークンで400、`case: `+指定可能トークン一覧メッセージ
- C07: `ConvertApiControllerTest#returns400ForMissingCase` — `case`キー欠落で400、`case: 必須項目です`
- C08: `ConvertApiControllerTest#returns400ForMalformedJson` — 不完全なJSONで400、`リクエストボディが不正です`
- C09: `ConvertApiControllerTest#returns400ForMissingInputKey` — `input`キー欠落で400、`input: 必須項目です`
- C10: `ConvertApiControllerTest#returns405ForGetRequest` — `GET /api/convert`は405(ステータスのみ確認)
- C11: `ConvertApiControllerTest#returns400WithRequiredMessageForBlankCase`（`@ValueSource`: `""`） — `case`が空文字で400、`case: 必須項目です`
- C12: `ConvertApiControllerTest#returns400WithRequiredMessageForBlankCase`（`@ValueSource`: `"  "`） — `case`が空白のみで400、`case: 必須項目です`

## 3. 変換メモ・抜け漏れ/要確認事項
- 各`@Test`は単一の入力パターン・検証の組合せのため、1メソッド=1列とした(分割なし)。`@ParameterizedTest`の`returns400WithRequiredMessageForBlankCase`は`@ValueSource`2値をC11/C12に分割した。
- `returns400ForMissingInput`(C03)はメソッド名が「欠落」だが実際の入力は空文字`""`である。従来は`$.error`の存在のみを確認していたが、今回値`input: 必須項目です`(README: `input`の欠落は400、`@NotBlank`のメッセージ)まで検証するよう強化し、C03のOU-3.2に◯を追加した(OU-3.1も引き続き満たす)。`input`キー自体の欠落(IN-2.6)は今回追加したテストで解消(C09)。
- `case`の空文字・空白のみ(IN-3.5)はテスト未作成。`@NotBlank`と`@CaseStyleToken`の両方が違反となり、`GlobalApiExceptionHandler`は`getFieldErrors().findFirst()`を採用するため、どちらのメッセージが返るかは制約の評価順に依存する(期待するメッセージが未決だった)。`input`・`case`が同時に不正な場合の優先順位も同様に未テスト。
  - → 仕様を決定し実装(今回のテストで検証): `case`の空文字・空白のみは「未入力」として扱い、`@CaseStyleToken`(`CaseStyleTokenValidator`)では有効とするため、違反は`@NotBlank`のみとなり、`case: 必須項目です`が決定的に返る(IN-3.5.1/IN-3.5.2 → OU-3.5、C11・C12)。`input`・`case`が同時に不正な場合の優先順位は引き続き未テスト。
  - → 解消: 決定済み・テスト済み(C11・C12)。未決の事項は残っていない。
- 1,000文字の境界は半角英字のみで確認。`@Size`はUTF-16のコード単位で数えるため、サロゲートペア(絵文字等)を含む場合は見かけの文字数と異なる。README「1,000文字」の数え方が未決だった。
  - → 解消(仕様として明記): 文字数はJavaの`char`(UTF-16のコード単位)で数え、サロゲートペア(絵文字や`𠮷`等)は1文字で2と数えることを`web/README.md`の「入力の上限」に明記した(上限は処理量を抑えるための目安)。サロゲートペアを含む境界値のテストは作成していない(`@Size`の既定の数え方どおりのため)。
- IN-4.3/OU-1.3(64KB超→413)は`RequestBodySizeLimitFilter`(`RequestBodySizeLimitTest`)の分担。IN-5.1/OU-1.4(500)は`GlobalApiExceptionHandlerTest`の単体テストで確認されているが、APIを通した結合テストは未作成。
- 正常系は`kebab-case`の1種類のみで`$.output`を検証(C02は200のみ)。他のケーススタイルの変換結果はcoreモジュールの分担。`RequestBodySizeLimitTest#acceptsChunkedBodyWithinTheLimit`でも`camelCase`の正常応答(`customerName`)を実HTTP経由で確認している。
- 正常応答・エラー応答のContent-Type(application/json)はテストで未確認。
- C10の405は、`@PostMapping`のみのパスに対するメソッド不一致としてSpring MVCがハンドラの呼び出し前(ハンドラの選択時)に判定するもので、`ConvertApiController`・`GlobalApiExceptionHandler`(`@RestController`のみが対象)の処理は経由しない。そのためステータスのみを確認し、応答本文・Content-Typeは確認していない(Spring既定の応答)。
- DIFF_SYNC(差分反映): 列C09(`returns400ForMissingInputKey`)、C10(`returns405ForGetRequest`)を追加し、既存列C03(`returns400ForMissingInput`)にOU-3.2の◯を追加した。行IN-1.3(`GET /api/convert`)、OU-1.5(405)を追加した。
- 意図的にテストしない項目: `case`が空文字・空白のみ(IN-3.5)の場合のメッセージ(`@NotBlank`と`@CaseStyleToken`の両方が違反し、どちらのメッセージを返すべきか仕様で未定のため)。
  - → 仕様を決定し実装(今回のテストで検証): 上記のとおり`case: 必須項目です`のみを返す(C11・C12)。
  - → 解消: 決定済み・テスト済み(C11・C12)のため、本項目は「意図的にテストしない項目」ではなくなった。
- DIFF_SYNC(差分反映): 列C11/C12(`returns400WithRequiredMessageForBlankCase`の`@ValueSource`2値を分割)を追加。見出しとなったIN-3.5の文言を調整し、行IN-3.5.1(空文字)、IN-3.5.2(空白のみ)を追加した(既存の列の振り直しはなし)。
- DIFF_SYNC(差分反映): テストの変更はなし。`case`の空文字・空白のみのメッセージに関する古い要確認の記載2件は決定済み・テスト済み(C11・C12)として解消を明記し、1,000文字の数え方(UTF-16のコード単位)は`web/README.md`への明記により解消とした(行・列の追加なし)。
