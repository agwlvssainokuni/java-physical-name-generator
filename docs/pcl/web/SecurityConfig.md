# PCL: SecurityConfig

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/SecurityConfig.java`, `web/src/main/java/cherry/pnamegen/web/PnamegenWebApplication.java`(関連: `web/src/main/resources/templates/convert.html`, `web/src/main/resources/static/css/convert.css`, `web/src/main/resources/static/css/theme.css`)
- テストクラス: `web/src/test/java/cherry/pnamegen/web/SecurityConfigTest.java`（間接的に検証: `web/src/test/java/cherry/pnamegen/web/ConvertFormControllerTest.java`, `web/src/test/java/cherry/pnamegen/web/ConvertApiControllerTest.java`, `web/src/test/java/cherry/pnamegen/web/ReloadActuatorEndpointTest.java`）
- モード: DIFF_SYNC(差分反映)
- 概要: Spring Securityを認証なし(`permitAll`)で構成し、HTTPセキュリティヘッダの付与とWEB UIフォームのCSRF保護を行う(`/api/**`・`/actuator/**`はCSRF対象外)。`UserDetailsServiceAutoConfiguration`を除外し、既定ユーザ・生成パスワードを作らない。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認可]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 認証情報なしのリクエスト | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[CSRF]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ WEB UIフォーム`POST /convert`をCSRFトークン付きで送信 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ WEB UIフォーム`POST /convert`をCSRFトークンなしで送信 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ WEB UIフォーム`POST /convert/download`をCSRFトークンなしで送信 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 本体ポートの対象外パス以外(`POST /admin/reload`)へCSRFトークンなしで送信 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 本体ポートの`POST /admin/reload`(旧エンドポイント)へCSRFトークン付きで送信 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ `POST /api/convert`へCSRFトークンなしで送信 |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 管理用ポートの`POST /actuator/reload`へCSRFトークンなしで送信 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-3 | **[レスポンスヘッダ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ HTTPでの任意のレスポンス(`GET /convert`等) | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ HTTPSでの任意のレスポンス(`GET /convert`、`secure(true)`) |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 管理用ポート(子コンテキスト)のレスポンス(`POST /actuator/reload`、実HTTP) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[起動構成]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `UserDetailsServiceAutoConfiguration`を除外して起動 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| IN | IN-5 | **[画面・静的リソース(CSPとの整合)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ `GET /convert`の画面HTML |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ `GET /css/convert.css`・`GET /css/theme.css`(静的リソース) |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[認可結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 認証を要求されない(401・ログイン画面へのリダイレクトにならない) | ◯ |  |  |  | ◯ |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| OU | OU-2 | **[CSRF判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 受理される(フォーム: 200) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 403 Forbiddenで拒否される |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2.3 | └ CSRF検証されずに受理される(`/api/**`: 200) |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ CSRF検証されずに受理される(`/actuator/**`: 204) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| OU | OU-2.5 | └ CSRF検証を通過したうえで404 Not Found(旧エンドポイントが存在しない) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[セキュリティヘッダ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `Content-Security-Policy: default-src 'self'` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.2 | └ `X-Frame-Options: DENY` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.3 | └ `Referrer-Policy: strict-origin-when-cross-origin` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ `X-Content-Type-Options: nosniff`(Spring Security既定) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.5 | └ `Strict-Transport-Security`に`max-age=31536000`と`includeSubDomains`を含む(HTTPS時) |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ HTTPでは`Strict-Transport-Security`を付与しない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.7 | └ 管理用ポートの応答にもセキュリティヘッダが付く(`SecurityFilterChain`が管理用ポートにも適用される) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[起動時]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ アプリケーションコンテキストが起動する |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-4.2 | └ `UserDetailsService`・生成パスワードが作られない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[画面・静的リソース(CSPとの整合)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 画面HTMLにインラインのスタイル(`style=`属性・`<style>`要素)を含まない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 画面HTMLが外部CSS`/css/theme.css`・`/css/convert.css`を参照する |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.3 | └ CSSが200・`text/css`で配信され、`.error-message`の定義(convert.css)・CSS変数の定義(theme.css)を含む |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `SecurityConfigTest#addsSecurityHeaders` — HTTPの`GET /convert`が200で、CSP・X-Frame-Options・X-Content-Type-Options・Referrer-Policyを付与
- C02: `SecurityConfigTest#addsHstsHeaderOnlyOverHttps[HTTPS]` — HTTPS(`secure(true)`)の`GET /convert`でHSTSを付与(1メソッド内の前半)
- C03: `SecurityConfigTest#addsHstsHeaderOnlyOverHttps[HTTP]` — HTTPの`GET /convert`ではHSTSを付与しない(同メソッドの後半)
- C04: `SecurityConfigTest#pageHasNoInlineStyleBlockedByCsp` — 画面HTMLにインラインスタイルがなく、外部CSSを参照
- C05: `SecurityConfigTest#servesStylesheetWithoutAuthentication` — `/css/convert.css`・`/css/theme.css`を認証なしで配信
- C06: `SecurityConfigTest#rejectsFormSubmissionWithoutCsrfToken` — CSRFトークンなしのフォームPOSTは403
- C07: `SecurityConfigTest#acceptsJsonApiRequestWithoutCsrfToken` — CSRFトークンなしの`POST /api/convert`は200
- C08: `SecurityConfigTest#legacyAdminReloadEndpointDoesNotExist` — CSRFトークン付きの`POST /admin/reload`は404
- C09: `SecurityConfigTest#doesNotConfigureUserDetailsService` — `UserDetailsService`のBeanが存在しない
- C10: `ConvertFormControllerTest#showsEmptyForm`（間接） — 認証なしの`GET /convert`が200(MockMvc、Securityフィルタ適用)
- C11: `ConvertFormControllerTest#convertsAndDisplaysResult`（間接） — CSRFトークン付き(`.with(csrf())`)のフォームPOSTが200(同クラスの他のPOSTテストも同様)
- C12: `ConvertApiControllerTest#convertsSuccessfully`（間接） — CSRFトークンなしの`POST /api/convert`が200(`RequestBodySizeLimitTest#acceptsChunkedBodyWithinTheLimit`でも実HTTPで同様に200)
- C13: `ReloadActuatorEndpointTest#reloadsOnManagementPortWithoutAuthenticationOrCsrfToken`（間接） — 管理用ポートでCSRFトークンなしの`POST /actuator/reload`が204
- C14: `ConvertApiControllerTest`ほか`@SpringBootTest`の各テスト（コンテキスト起動、間接） — 除外設定付きの`PnamegenWebApplication`で起動できる
- C15: `SecurityConfigTest#rejectsDownloadSubmissionWithoutCsrfToken` — CSRFトークンなしの`POST /convert/download`は403
- C16: `SecurityConfigTest#rejectsLegacyAdminReloadWithoutCsrfToken` — CSRF対象外以外のパス(`POST /admin/reload`)へCSRFトークンなしで送ると403
- C17: `ReloadActuatorEndpointTest#securityFilterChainAlsoAppliesToTheManagementPort`（間接） — 管理用ポートでCSRFトークンなしの`POST /actuator/reload`が204で、CSP・X-Frame-Options・X-Content-Type-Optionsが付く

## 3. 変換メモ・抜け漏れ/要確認事項
- 専用テストクラス`SecurityConfigTest`(MockMvc、Securityフィルタ適用)を列C01〜C09とし、従来の間接検証の列(C10〜C14)も引き続き有効なため残した。`addsHstsHeaderOnlyOverHttps`はHTTPS/HTTPの独立した2リクエストを含むため2列(C02/C03)に分割した。それ以外は1メソッド=1列。
- 従来のテスト未作成項目(CSRFトークンなしのフォームPOSTが403: IN-2.2/OU-2.2、セキュリティヘッダ一式: OU-3.1〜3.5、`UserDetailsService`が作られない: OU-4.2)は今回追加したテストで解消(C01〜C03、C06、C09)。HTTPでHSTSを付与しないこと(OU-3.6)も追加で確認された。
- CSRFトークンなしの`POST /convert/download`(IN-2.3)が403となることは今回追加したテストで解消(C15)。
- 旧エンドポイント`/admin/reload`は、従来`ReloadActuatorEndpointTest#legacyAdminReloadEndpointIsRemoved`(CSRFトークンなしで403)で確認していたが、エンドポイントの有無を判別できないため削除され、CSRFトークン付きで404を確認するC08に置き換わった。CSRFトークンなしで403となること(IN-2.4)は今回追加したテストで解消(C16)。C08(CSRFトークン付きで404)と合わせ、CSRF対象外が`/api/**`・`/actuator/**`に限られ、それ以外のパスはCSRF保護の対象であることを確認できる。
- CSRF対象外(`/api/**`)はC07で直接確認されるようになった。C12は従来どおりの間接確認。
- C13は204を確認するが、管理用ポート(子コンテキスト)に`SecurityFilterChain`が適用されているかは直接確認していないため、「CSRF対象外だから受理された」のか「フィルタが適用されていないから受理された」のかを区別できなかった。
  - → 解消: `ReloadActuatorEndpointTest#securityFilterChainAlsoAppliesToTheManagementPort`(C17)で、管理用ポートの応答にも`SecurityConfig`のセキュリティヘッダ(CSP・X-Frame-Options・X-Content-Type-Options)が付くことを確認した。したがってフィルタは管理用ポートにも適用されており、204はCSRF対象外(`/actuator/**`)の設定によるものである。`web/README.md`にも「これらの設定は管理用ポートにも適用されます」と明記された。
- HSTSはSpring Securityの既定でHTTPSのリクエストにのみ付与されるため、HTTPで直接公開する構成では送出されない(C02/C03はMockMvcの`secure(true)`で確認)。TLS終端(リバースプロキシ)の前提と`X-Forwarded-Proto`の扱いが未決だった。
  - → 解消(仕様として明記): `web/README.md`の「セキュリティ」に、HSTSはHTTPSのリクエストにのみ付与されること、TLSをリバースプロキシで終端する構成ではプロキシが`X-Forwarded-Proto`を付与し`server.forward-headers-strategy: native`(または`framework`)を設定すること、HTTPのみの運用ではHSTSを送出しないことを明記した。プロキシ経由の構成のテストは作成していない(設定による運用上の前提のため)。
- 従来の「コードとのズレ候補」(`convert.html`のエラーメッセージの`style="color:red;"`がCSP`default-src 'self'`でブロックされ赤字表示が効かない)は修正済み: インラインのスタイルを削除して`class="error-message"`を付け、スタイルを外部CSS`static/css/convert.css`へ移動した。C04(インラインスタイルなし・外部CSS参照)とC05(CSSの配信)で検証されている。ただし、実ブラウザでCSPに違反せずスタイルが適用されること(表示色)は文字列検査のみで、ブラウザでの確認はない。
- DIFF_SYNC(差分反映): `SecurityConfigTest`の列C01〜C09を追加(`addsHstsHeaderOnlyOverHttps`は2列に分割)。旧C05(`ReloadActuatorEndpointTest#legacyAdminReloadEndpointIsRemoved`、テスト削除)を削除し、行IN-2.3(旧)はIN-2.4として◯なしで残した。旧C01〜C04をC10〜C13、旧C06をC14に振り直した。行を追加: IN-2.3(`/convert/download`をCSRFトークンなし)、IN-2.5、IN-5.1/5.2、OU-2.5、OU-3.6、OU-5.1〜5.3。旧IN-2.2は`/convert`と`/convert/download`をIN-2.2/IN-2.3に分割し、旧IN-2.4/IN-2.5はIN-2.6/IN-2.7に振り直した。
- DIFF_SYNC(差分反映): 列C15(`rejectsDownloadSubmissionWithoutCsrfToken`)、C16(`rejectsLegacyAdminReloadWithoutCsrfToken`)を追加(既存の列の振り直し・行の追加はなし)。
- 意図的にテストしない項目: 管理用ポートが非ループバックアドレスから到達できないこと(ネットワーク構成の準備が必要なため。`ReloadActuatorEndpoint`のPCLのIN-2.4を参照)。
- DIFF_SYNC(差分反映): 列C17(`ReloadActuatorEndpointTest#securityFilterChainAlsoAppliesToTheManagementPort`、他クラスによる間接検証)を追加し、行IN-3.3(管理用ポートのレスポンス)、OU-3.7(管理用ポートにもヘッダが付く)を追加した。HSTSとTLS終端の扱いは`web/README.md`への明記により解消とした(行の削除・既存列の振り直しなし)。
