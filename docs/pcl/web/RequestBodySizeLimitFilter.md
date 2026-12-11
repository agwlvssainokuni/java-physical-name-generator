# PCL: RequestBodySizeLimitFilter

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/RequestBodySizeLimitFilter.java`, `web/src/main/java/cherry/pnamegen/web/RequestLimitConfig.java`
- テストクラス: `web/src/test/java/cherry/pnamegen/web/RequestBodySizeLimitTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: JSON API(`/api/*`)のリクエストボディを64KBに制限するサーブレットフィルタ。`Content-Length`が上限超過なら即時413を返し、長さ不明(チャンク転送)の場合は読み込みバイト数を数えて超過時に例外を送出する(`GlobalApiExceptionHandler`が413に変換)。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[対象パス]** |  |  |  |
| IN | IN-1.1 | └ `POST /api/convert`(Content-Type: application/json、実HTTP) | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ `/api/*`以外のパス(`/convert`等) |  |  |  |
| IN | IN-2 | **[ボディの送信方式]** |  |  |  |
| IN | IN-2.1 | └ `Content-Length`あり | ◯ |  |  |
| IN | IN-2.2 | └ チャンク転送(`Content-Length`なし) |  | ◯ | ◯ |
| IN | IN-3 | **[ボディの大きさ]** |  |  |  |
| IN | IN-3.1 | └ 64KB超(正常なJSONに空白65,536バイトを詰めたもの) | ◯ | ◯ |  |
| IN | IN-3.2 | └ 上限以内(`{"input":"顧客名","case":"camelCase"}`) |  |  | ◯ |
| IN | IN-3.3 | └ ちょうど64KB(65,536バイト) |  |  |  |
| IN | IN-3.4 | └ 64KB+1バイト(65,537バイト) |  |  |  |
| OU | OU-1 | **[HTTPステータス]** |  |  |  |
| OU | OU-1.1 | └ 413 Content Too Large | ◯ | ◯ |  |
| OU | OU-1.2 | └ 200 OK |  |  | ◯ |
| OU | OU-2 | **[レスポンスボディ]** |  |  |  |
| OU | OU-2.1 | └ `{"error":"リクエストボディが大きすぎます(上限: 64KB)"}`と完全一致 | ◯ |  |  |
| OU | OU-2.2 | └ `RequestBodySizeLimitFilter.MESSAGE`を含む |  | ◯ |  |
| OU | OU-2.3 | └ `{"input":"顧客名","output":"customerName"}`と完全一致 |  |  | ◯ |
| OU | OU-2.4 | └ 413応答の`Content-Type: application/json;charset=UTF-8` |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `RequestBodySizeLimitTest#rejectsOversizedBodyWithContentLength` — Content-Length付きで上限超過は413と固定JSON
- C02: `RequestBodySizeLimitTest#rejectsOversizedChunkedBody` — チャンク転送で上限超過は413とメッセージ
- C03: `RequestBodySizeLimitTest#acceptsChunkedBodyWithinTheLimit` — チャンク転送で上限以内は通常どおり変換

## 3. 変換メモ・抜け漏れ/要確認事項
- 各`@Test`は単一の組合せのため1メソッド=1列。
- 境界値(ちょうど64KB=受理、64KB+1バイト=拒否、IN-3.3/IN-3.4)はテスト未作成。テストの超過ボディは上限+約40バイトで、境界の`>`/`>=`の取り違えを検出できない。
- `Content-Length`あり×上限以内の組合せは本テストクラスでは未作成だが、`ConvertApiControllerTest`(MockMvc、フィルタ適用)の正常系で間接的に確認されている。
- `/api/*`以外のパスにフィルタが適用されないこと(IN-1.2、`RequestLimitConfig`の`addUrlPatterns`)はテスト未作成。フォーム(`/convert`)はTomcatの`maxPostSize`等の既定の制限のみとなる。[要確認: フォームのPOSTボディ上限を別途設けるか]
- 413応答のContent-Type(OU-2.4)は未確認。C02はJSON全体ではなくメッセージの部分一致のみ(ハンドラ経由のため本文形式は`ErrorResponse`のシリアライズ結果に依存)。
- チャンク転送の超過検出は`HttpMessageNotReadableException`の原因連鎖に依存するため、ボディを`@RequestBody`以外の方法で読むAPIを追加した場合は`handleOther`で500となる可能性がある。[要確認: 将来のAPI追加時の扱い]
