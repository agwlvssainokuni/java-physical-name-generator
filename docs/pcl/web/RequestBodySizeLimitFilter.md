# PCL: RequestBodySizeLimitFilter

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/RequestBodySizeLimitFilter.java`, `web/src/main/java/cherry/pnamegen/web/RequestLimitConfig.java`
- テストクラス: `web/src/test/java/cherry/pnamegen/web/RequestBodySizeLimitTest.java`（他クラスのテストで検証: `web/src/test/java/cherry/pnamegen/web/ConvertFormControllerTest.java`, `web/src/test/java/cherry/pnamegen/web/GlobalApiExceptionHandlerTest.java`）
- モード: DIFF_SYNC(差分反映)
- 概要: JSON API(`/api/*`)のリクエストボディを64KBに制限するサーブレットフィルタ。`Content-Length`が上限超過なら即時413を返し、長さ不明(チャンク転送)の場合は読み込みバイト数を数えて超過時に例外を送出する(`GlobalApiExceptionHandler`が413に変換)。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象パス]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `POST /api/convert`(Content-Type: application/json、実HTTP) | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ `/api/*`以外のパス(`POST /convert`、フォーム送信、MockMvc) |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[ボディの送信方式]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `Content-Length`あり | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ チャンク転送(`Content-Length`なし) |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |
| IN | IN-3 | **[ボディの大きさ]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 64KB超(上限+1,024バイト=66,560バイト、正常なJSONの末尾を空白で埋めたもの) | ◯ |  |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 上限以内(`{"input":"顧客名","case":"camelCase"}`) |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ ちょうど64KB(65,536バイト) |  | ◯ |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.4 | └ 64KB+1バイト(65,537バイト) |  |  | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-3.5 | └ 64KB超のフォームボディ(`inputText`に半角"a"を65,536+1,024文字) |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[超過の検出経路]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `PayloadTooLargeException`が想定外の例外に包まれて`GlobalApiExceptionHandler#handleOther`に到達(`@RequestBody`以外の方法でボディを読んだ場合を想定、単体テストで直接呼出し) |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[HTTPステータス]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 413 Content Too Large | ◯ |  | ◯ | ◯ |  |  | ◯ |  | ◯ | ◯ |
| OU | OU-1.2 | └ 200 OK |  | ◯ |  |  | ◯ | ◯ |  | ◯ |  |  |
| OU | OU-2 | **[レスポンスボディ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `{"error":"リクエストボディが大きすぎます(上限: 64KB)"}`と完全一致 | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ `RequestBodySizeLimitFilter.MESSAGE`を含む |  |  |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ `{"input":"顧客名","output":"customerName"}`と完全一致 |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 413応答(`Content-Length`による拒否)の`Content-Type`が`application/json`互換で、文字コードがUTF-8 |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.5 | └ フォーム画面に変換結果(「,」+入力)を表示する(フィルタが適用されない) |  |  |  |  |  | ◯ |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `RequestBodySizeLimitTest#rejectsOversizedBodyWithContentLength` — Content-Length付きで上限超過は413と固定JSON
- C02: `RequestBodySizeLimitTest#acceptsBodyOfExactlyTheLimit` — Content-Length付きでちょうど64KBは200
- C03: `RequestBodySizeLimitTest#rejectsBodyOfOneByteOverTheLimit` — Content-Length付きで64KB+1バイトは413
- C04: `RequestBodySizeLimitTest#rejectsOversizedChunkedBody` — チャンク転送で上限超過は413とメッセージ
- C05: `RequestBodySizeLimitTest#acceptsChunkedBodyWithinTheLimit` — チャンク転送で上限以内は通常どおり変換
- C06: `ConvertFormControllerTest#bodySizeLimitOfJsonApiDoesNotApplyToTheForm`（他クラスのテストで検証） — `/api/*`以外のフォーム送信には64KB超でもフィルタが適用されない
- C07: `RequestBodySizeLimitTest#rejectsOversizedBodyWithJsonContentType` — Content-Length付きで上限超過の413応答は`Content-Type`が`application/json`互換・UTF-8
- C08: `RequestBodySizeLimitTest#acceptsChunkedBodyOfExactlyTheLimit` — チャンク転送でちょうど64KBは200
- C09: `RequestBodySizeLimitTest#rejectsChunkedBodyOfOneByteOverTheLimit` — チャンク転送で64KB+1バイトは413
- C10: `GlobalApiExceptionHandlerTest#payloadTooLargeIsReportedAs413EvenWhenWrappedInAnUnexpectedException`（他クラスのテストで検証） — 原因連鎖に`PayloadTooLargeException`を含む想定外の例外も413と`MESSAGE`

## 3. 変換メモ・抜け漏れ/要確認事項
- 各`@Test`は単一の組合せのため1メソッド=1列。C06は`ConvertFormControllerTest`(MockMvc、`@AutoConfigureMockMvc`によりフィルタ登録の`addUrlPatterns`が適用される)のテストで、本フィルタの対象パスの境界を確認するため他クラスのテストとして列に加えた。
- 境界値(ちょうど64KB=受理、64KB+1バイト=拒否、IN-3.3/IN-3.4)は今回追加したテストで解消(C02/C03)。チャンク転送側の境界(読み込みバイト数の`>`/`>=`)も今回追加したテストで解消(C08/C09、`ofInputStream`で送信)。
- `/api/*`以外のパスにフィルタが適用されないこと(IN-1.2、`RequestLimitConfig`の`addUrlPatterns`)は今回追加したテストで解消(C06)。ただしMockMvcのためTomcatの`maxPostSize`等の制限は経由しない。フォーム(`/convert`)の大きさの制限はTomcatの既定と`ConvertFormModel`の100,000文字の検証のみとなる(フォームのPOSTボディ上限を別途設けるかが未決だった)。
  - → 解消(仕様として明記): フォーム送信全体にはTomcatの既定の上限(2MB)が適用され、100,000文字の検証のほうが先に作用することを`web/README.md`の「入力の上限」に明記した(別途の上限は設けない)。Tomcatの上限はMockMvcでは経由しないため、テストは作成していない。
- `Content-Length`あり×上限以内の組合せはC02(ちょうど64KB)で確認されるようになった(`ConvertApiControllerTest`の正常系でも間接的に確認)。
- `Content-Length`による413応答のContent-Type(OU-2.4)は今回追加したテストで解消(C07、`application/json`互換かつcharsetがUTF-8)。チャンク転送による413応答のContent-Typeは未確認(`ErrorResponse`のシリアライズ結果に依存)。C03は413のステータスのみで本文は未確認。C04はJSON全体ではなくメッセージの部分一致のみ(ハンドラ経由のため本文形式は`ErrorResponse`のシリアライズ結果に依存)。
- チャンク転送の超過検出は`HttpMessageNotReadableException`の原因連鎖に依存するため、ボディを`@RequestBody`以外の方法で読むAPIを追加した場合は`handleOther`で500となる可能性がある(将来のAPI追加時の扱いが未決だった)。
  - → 解消: `GlobalApiExceptionHandler#handleOther`が、原因連鎖のどこかに`PayloadTooLargeException`を含む例外を413と`MESSAGE`で応答するよう変更した。`GlobalApiExceptionHandlerTest#payloadTooLargeIsReportedAs413EvenWhenWrappedInAnUnexpectedException`(他クラス)で検証し、列C10として対応付けた(行IN-4.1)。
- DIFF_SYNC(差分反映): 列C02(`acceptsBodyOfExactlyTheLimit`)、C03(`rejectsBodyOfOneByteOverTheLimit`)、C06(`ConvertFormControllerTest#bodySizeLimitOfJsonApiDoesNotApplyToTheForm`、他クラス)を追加し、旧C02/C03をC04/C05に振り直した。行IN-3.5・OU-2.5を追加し、IN-1.2・IN-3.1の記述をテストの実態(フォーム送信、超過ボディ=上限+1,024バイト)に合わせて更新した。
- DIFF_SYNC(差分反映): 列C07(`rejectsOversizedBodyWithJsonContentType`)、C08(`acceptsChunkedBodyOfExactlyTheLimit`)、C09(`rejectsChunkedBodyOfOneByteOverTheLimit`)を追加。OU-2.4の記述を検証内容に合わせて具体化した(行の追加・既存の列の振り直しはなし)。
- DIFF_SYNC(差分反映): 列C10(`GlobalApiExceptionHandlerTest#payloadTooLargeIsReportedAs413EvenWhenWrappedInAnUnexpectedException`、他クラス)を追加し、行IN-4(見出し)、IN-4.1(想定外の例外に包まれた超過)を追加した。フォームのボディ上限は`web/README.md`への明記により解消とした(行の削除・既存列の振り直しなし)。
