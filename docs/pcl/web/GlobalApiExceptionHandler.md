# PCL: GlobalApiExceptionHandler

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/GlobalApiExceptionHandler.java`, `web/src/main/java/cherry/pnamegen/web/ErrorResponse.java`
- テストクラス: `web/src/test/java/cherry/pnamegen/web/GlobalApiExceptionHandlerTest.java`
- モード: DIFF_SYNC(差分反映)
- 概要: `@RestController`(JSON API)で発生した例外を、`{"error": ...}`形式のJSONとHTTPステータス(400/413/500、またはSpringが定めるステータス)に変換する。サーバ側障害の詳細はレスポンスに含めずログにのみ出力する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力検証エラー(`handleValidation`)]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ フィールドエラーあり(`@JsonProperty`の項目名に読み替え) |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ フィールドエラーなし(グローバルエラー`ObjectError`のみ、パラメータは`ConvertApiController#convert`の第1引数) |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[ボディ解釈不能(`handleUnreadable`)]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 原因連鎖に`PayloadTooLargeException`を含む |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 上記以外(JSON構文エラー等) |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[変換エラー(`handleConversionError`)]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `PhysicalNameConversionException`(メッセージに内部パス`/secret/dict.csv`を含む) | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[その他の例外(`handleOther`)]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ Springの`ErrorResponse`実装(`ResponseStatusException(409, "競合しています")`) |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ Springの`ErrorResponse`実装で`detail`が`null`(`ResponseStatusException(409)`) |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.3 | └ 想定外の例外(`IllegalStateException("secret detail")`) |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 想定外の例外に包まれた`PayloadTooLargeException`(`IllegalStateException(new PayloadTooLargeException())`、原因連鎖に含む) |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-5 | **[項目名の読み替え(`jsonPropertyName(型, 項目名)`)]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ `ConvertRequest`の`@JsonProperty("case")`付きの項目`caseToken` |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-5.2 | └ `ConvertRequest`の`@JsonProperty`なしの項目`input` |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-5.3 | └ `ConvertRequest`に存在しない(入れ子の)項目`nested.path` |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-5.4 | └ `@JsonProperty`の`value`が空(テスト用の型`EmptyJsonPropertyValue`の項目`value`) |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[HTTPステータス]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 400 Bad Request |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 413 Content Too Large |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ 元の例外のステータスを維持(409 Conflict) |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 500 Internal Server Error | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[`ErrorResponse.error`]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 「{JSON項目名}: {メッセージ}」 |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 「不正なリクエストです」 |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ `RequestBodySizeLimitFilter.MESSAGE` |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.4 | └ 「リクエストボディが不正です」 |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 内部詳細(ファイルパス・例外メッセージ)を含まない | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 「変換処理中にエラーが発生しました」 | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ 元の例外の`detail`(「競合しています」) |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ `detail`が`null`の場合「リクエストを処理できません」 |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.9 | └ 「内部エラーが発生しました」 |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[`jsonPropertyName`の戻り値]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `case`(`@JsonProperty`の値) |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ `input`(項目名そのまま) |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ `nested.path`(項目名そのまま) |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.4 | └ `value`(項目名そのまま) |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[ログ出力]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 4xxはdebugレベル、5xxはerrorレベル(スタックトレース付き) |  |  |  |  |  |  |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `GlobalApiExceptionHandlerTest#conversionErrorIsReportedAsServerErrorWithoutInternalDetails` — 変換エラーは500、内部パスを含まない
- C02: `GlobalApiExceptionHandlerTest#unexpectedExceptionIsReportedAsServerErrorWithoutInternalDetails` — 想定外の例外は500、固定メッセージ
- C03: `GlobalApiExceptionHandlerTest#exceptionWithSpringDefinedStatusKeepsThatStatus` — Springがステータスを定める例外はそのステータスとdetail
- C04: `GlobalApiExceptionHandlerTest#jsonPropertyNameUsesJsonPropertyAnnotation` — `@JsonProperty`の名前に読み替え
- C05: `GlobalApiExceptionHandlerTest#jsonPropertyNameFallsBackToFieldName`（1つ目の`assertEquals`: `input`） — 注釈なしは項目名のまま
- C06: `GlobalApiExceptionHandlerTest#jsonPropertyNameFallsBackToFieldName`（2つ目の`assertEquals`: `nested.path`） — 存在しない項目は項目名のまま
- C07: `GlobalApiExceptionHandlerTest#validationErrorWithoutFieldErrorsIsReportedAsBadRequest` — フィールドエラーがない入力検証エラーは400、「不正なリクエストです」
- C08: `GlobalApiExceptionHandlerTest#exceptionWithSpringDefinedStatusButNoDetailUsesDefaultMessage` — `detail`が`null`のSpringの`ErrorResponse`はそのステータスと既定文言(前提として`getBody().getDetail()`が`null`であることも確認)
- C09: `GlobalApiExceptionHandlerTest#jsonPropertyNameFallsBackToFieldNameWhenJsonPropertyValueIsEmpty` — `@JsonProperty`の`value`が空なら項目名のまま
- C10: `GlobalApiExceptionHandlerTest#payloadTooLargeIsReportedAs413EvenWhenWrappedInAnUnexpectedException` — 原因連鎖に`PayloadTooLargeException`を含む想定外の例外は`handleOther`でも413と`RequestBodySizeLimitFilter.MESSAGE`

## 3. 変換メモ・抜け漏れ/要確認事項
- `jsonPropertyNameFallsBackToFieldName`は独立した2つの入力パターン(既存項目/存在しない項目)を含むため、C05とC06に分割した。それ以外は1メソッド=1列。
- C02のOU-2.5は、`error`が固定文言「内部エラーが発生しました」と完全一致することから「secret detail」を含まないことが導かれるとして◯とした。
- C01は従来、内部パスを含まないことのみを確認していたが、返却メッセージ「変換処理中にエラーが発生しました」(OU-2.6)の値まで検証するよう強化し、C01のOU-2.6に◯を追加した(今回追加したテストで解消)。
- 本テストクラスでは`handleValidation`(IN-1)・`handleUnreadable`(IN-2)を直接テストしていない(◯なし)。ただし次のとおり他のテストで間接的に検証されている: IN-1.1→OU-1.1/OU-2.1は`ConvertApiControllerTest`(`returns400ForBlankInputWithItsJsonName`、`returns400ForTooLongInput`、`returns400ForInvalidCase`、`returns400ForMissingCase`)、IN-2.2→OU-1.1/OU-2.4は`ConvertApiControllerTest#returns400ForMalformedJson`、IN-2.1→OU-1.2/OU-2.3は`RequestBodySizeLimitTest#rejectsOversizedChunkedBody`(チャンク転送で413、本文に`MESSAGE`を含む)。
- フィールドエラーなしの場合の「不正なリクエストです」(IN-1.2/OU-2.2)、`detail`が`null`の場合の既定文言(IN-4.2/OU-2.8)、`@JsonProperty`の`value`が空の場合(IN-5.4)は今回追加したテストで解消(C07〜C09)。C07は`ConvertApiController#convert`の第1引数の`MethodParameter`と、`ObjectError`のみを持つ`BeanPropertyBindingResult`から`MethodArgumentNotValidException`を組み立てる。C09はテスト用の型(`@JsonProperty`のみを付けた項目を持つレコード)で確認する。
- `@RestControllerAdvice(annotations = RestController.class)`により、WEB UI(`ConvertFormController`)の例外は対象外となる点はテストで未確認。また、405/415等Springが定めるステータスの例外を実際のAPI経由で受けた場合の応答も未テスト(`GET /api/convert`の405は`ConvertApiController`のPCLのC10で確認したが、ハンドラ選択前に判定されるため本クラスは経由せず、本文も未確認)。
- DIFF_SYNC(差分反映): 列C07(`validationErrorWithoutFieldErrorsIsReportedAsBadRequest`)、C08(`exceptionWithSpringDefinedStatusButNoDetailUsesDefaultMessage`)、C09(`jsonPropertyNameFallsBackToFieldNameWhenJsonPropertyValueIsEmpty`)を追加し、既存列C01にOU-2.6の◯を追加した。行OU-3.4を追加し、IN-1.2・IN-4.2・IN-5・IN-5.1〜5.4の記述をテストの実態(使用する型・例外)に合わせて具体化した。
- 意図的にテストしない項目: ログレベルの使い分け(OU-4.1。ログ出力の捕捉が必要で、応答の振る舞いではないため)。
- DIFF_SYNC(差分反映): `handleOther`が原因連鎖に`PayloadTooLargeException`を含む例外を413とするよう変更されたため、列C10(`payloadTooLargeIsReportedAs413EvenWhenWrappedInAnUnexpectedException`)を追加し、行IN-4.4を追加した(OU-1.2・OU-2.3に◯。行の削除・既存列の振り直しなし)。`@RequestBody`以外の方法でボディを読むAPIを追加した場合の扱い(`RequestBodySizeLimitFilter`のPCLの要確認事項)はこれで解消し、同PCLのC10としても対応付けた。
