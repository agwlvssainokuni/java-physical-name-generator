# PCL: SecurityConfig

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/SecurityConfig.java`, `web/src/main/java/cherry/pnamegen/web/PnamegenWebApplication.java`
- テストクラス: 専用テストなし（間接的に検証: `web/src/test/java/cherry/pnamegen/web/ConvertFormControllerTest.java`, `web/src/test/java/cherry/pnamegen/web/ConvertApiControllerTest.java`, `web/src/test/java/cherry/pnamegen/web/ReloadActuatorEndpointTest.java`）
- モード: JUNIT_TO_MATRIX(全列)
- 概要: Spring Securityを認証なし(`permitAll`)で構成し、HTTPセキュリティヘッダの付与とWEB UIフォームのCSRF保護を行う(`/api/**`・`/actuator/**`はCSRF対象外)。`UserDetailsServiceAutoConfiguration`を除外し、既定ユーザ・生成パスワードを作らない。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認可]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 認証情報なしのリクエスト | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2 | **[CSRF]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ WEB UIフォーム`POST /convert`をCSRFトークン付きで送信 |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ WEB UIフォーム`POST /convert`・`/convert/download`をCSRFトークンなしで送信 |  |  |  |  |  |  |
| IN | IN-2.3 | └ 本体ポートの対象外パス以外(`POST /admin/reload`)へCSRFトークンなしで送信 |  |  |  |  | ◯ |  |
| IN | IN-2.4 | └ `POST /api/convert`へCSRFトークンなしで送信 |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ 管理用ポートの`POST /actuator/reload`へCSRFトークンなしで送信 |  |  |  | ◯ |  |  |
| IN | IN-3 | **[レスポンスヘッダ]** |  |  |  |  |  |  |
| IN | IN-3.1 | └ HTTPでの任意のレスポンス(`GET /convert`等) |  |  |  |  |  |  |
| IN | IN-3.2 | └ HTTPSでの任意のレスポンス |  |  |  |  |  |  |
| IN | IN-4 | **[起動構成]** |  |  |  |  |  |  |
| IN | IN-4.1 | └ `UserDetailsServiceAutoConfiguration`を除外して起動 |  |  |  |  |  | ◯ |
| OU | OU-1 | **[認可結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 認証を要求されない(401・ログイン画面へのリダイレクトにならない) | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-2 | **[CSRF判定]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 受理される(フォーム: 200) |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 403 Forbiddenで拒否される |  |  |  |  | ◯ |  |
| OU | OU-2.3 | └ CSRF検証されずに受理される(`/api/**`: 200) |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ CSRF検証されずに受理される(`/actuator/**`: 204) |  |  |  | ◯ |  |  |
| OU | OU-3 | **[セキュリティヘッダ]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ `Content-Security-Policy: default-src 'self'` |  |  |  |  |  |  |
| OU | OU-3.2 | └ `X-Frame-Options: DENY` |  |  |  |  |  |  |
| OU | OU-3.3 | └ `Referrer-Policy: strict-origin-when-cross-origin` |  |  |  |  |  |  |
| OU | OU-3.4 | └ `X-Content-Type-Options: nosniff`(Spring Security既定) |  |  |  |  |  |  |
| OU | OU-3.5 | └ `Strict-Transport-Security: max-age=31536000 ; includeSubDomains`(HTTPS時のみ) |  |  |  |  |  |  |
| OU | OU-4 | **[起動時]** |  |  |  |  |  |  |
| OU | OU-4.1 | └ アプリケーションコンテキストが起動する |  |  |  |  |  | ◯ |
| OU | OU-4.2 | └ `UserDetailsService`・生成パスワードが作られない |  |  |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ConvertFormControllerTest#showsEmptyForm` — 認証なしの`GET /convert`が200(MockMvc、Securityフィルタ適用)
- C02: `ConvertFormControllerTest#convertsAndDisplaysResult` — CSRFトークン付き(`.with(csrf())`)のフォームPOSTが200(同クラスの他のPOSTテストも同様)
- C03: `ConvertApiControllerTest#convertsSuccessfully` — CSRFトークンなしの`POST /api/convert`が200(`RequestBodySizeLimitTest#acceptsChunkedBodyWithinTheLimit`でも実HTTPで同様に200)
- C04: `ReloadActuatorEndpointTest#reloadsOnManagementPortWithoutAuthenticationOrCsrfToken` — 管理用ポートでCSRFトークンなしの`POST /actuator/reload`が204
- C05: `ReloadActuatorEndpointTest#legacyAdminReloadEndpointIsRemoved` — 本体ポートでCSRFトークンなしの`POST /admin/reload`が403
- C06: `ConvertApiControllerTest`ほか`@SpringBootTest`の各テスト（コンテキスト起動） — 除外設定付きの`PnamegenWebApplication`で起動できる

## 3. 変換メモ・抜け漏れ/要確認事項
- 専用テストクラスがないため、他クラスのテストのうち本クラスの振る舞いを実際に観測しているものだけを列とした。各列は対応表のテストメソッド1つを代表として採用した。
- CSRF対象外(`/api/**`)は、`ConvertApiControllerTest`がMockMvc(`@AutoConfigureMockMvc`によりSecurityフィルタ適用)でCSRFトークンなしにPOSTして200を得ており、間接的に検証されている(C03)。CSRF対象外の確認を目的としたテストではないが、除外設定が外れると403で失敗するため退行は検出できる。
- C04は204を確認するが、管理用ポート(子コンテキスト)に`SecurityFilterChain`が適用されているかは直接確認していないため、「CSRF対象外だから受理された」のか「フィルタが適用されていないから受理された」のかを区別できない。[要確認]
- テスト未作成: CSRFトークンなしのフォームPOSTが403となること(IN-2.2、WEB UIのCSRF保護の本体)、セキュリティヘッダ一式(OU-3.1〜3.5: CSP、X-Frame-Options、Referrer-Policy、X-Content-Type-Options、HSTS)、`UserDetailsService`が作られないこと(OU-4.2)。
- HSTSはSpring Securityの既定でHTTPSのリクエストにのみ付与されるため、HTTPで直接公開する構成では送出されない。[要確認: TLS終端(リバースプロキシ)の前提と`X-Forwarded-Proto`の扱い]
- コードとのズレ候補: `convert.html`のエラーメッセージに`style="color:red;"`のインライン属性があるが、CSP`default-src 'self'`(`style-src`の指定なし)ではインラインスタイルがブロックされ、赤字表示が効かない。[要確認: CSPに`style-src`を追加するか、スタイルを外部CSSに移すか]
