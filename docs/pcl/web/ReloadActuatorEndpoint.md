# PCL: ReloadActuatorEndpoint

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/ReloadActuatorEndpoint.java`, `web/src/main/resources/application.yml`(`management.server`・`management.endpoints`設定)(関連: `web/src/main/java/cherry/pnamegen/web/ErrorResponse.java`)
- テストクラス: `web/src/test/java/cherry/pnamegen/web/ReloadActuatorEndpointTest.java`, `web/src/test/java/cherry/pnamegen/web/ReloadActuatorEndpointDictionaryTest.java`
- モード: DIFF_SYNC(差分反映)
- 概要: Actuatorエンドポイント`reload`(`POST /actuator/reload`)で辞書を再読み込みする(成功時204。失敗時は500と`{"error": "..."}`を返し、エラーレベルでログを出力して以前の辞書を引き続き使用する)。管理用ポート(既定`127.0.0.1:8081`)でのみ公開し、アプリケーション本体のポートからは到達できない。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[管理用サーバ設定(テスト時)]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `management.server.address`: application.ymlの値(`127.0.0.1`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ `management.server.port=0`・本体ポートともに空きポート(RANDOM_PORT) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ `management.server.port`: 既定値`8081`のまま |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 辞書: 一時ファイル(`顧客=customer`、`名=name`)を`@DynamicPropertySource`で指定し、各テスト前に初期内容へ戻して再読み込み |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-2 | **[リクエスト(実HTTP、認証なし・CSRFトークンなし・ボディなし)]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 管理用ポートへ`POST /actuator/reload` |  | ◯ |  | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ 本体ポートへ`POST /actuator/reload` |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 本体ポートへ`POST /admin/reload`(旧エンドポイント) |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ ループバック以外のアドレスから管理用ポートへアクセス |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 管理用ポートへ`GET /actuator/reload` |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[再読み込み処理]** |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 辞書の再読み込みに失敗(辞書ファイルを削除してから`POST /actuator/reload`) |  |  |  |  | ◯ |  |  |
| IN | IN-3.2 | └ 辞書ファイルを書き換え(`顧客=client`)、管理用ポートへ`POST /actuator/reload` |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1 | **[設定値]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `management.server.address` = `127.0.0.1` | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[HTTPステータス]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 204 No Content |  | ◯ |  | ◯ | ◯ |  | ◯ |
| OU | OU-2.2 | └ 404 Not Found |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 403 Forbidden |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ [仕様変更] 再読み込み失敗時は5xx(実測500 Internal Server Error)(→ 仕様を決定しOU-2.6・OU-4.1へ) |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 4xx(`GET`は受け付けない。実測405 Method Not Allowed) |  |  |  |  |  | ◯ |  |
| OU | OU-2.6 | └ 再読み込み失敗時は500 Internal Server Error(ちょうど500) |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[副作用]** |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 辞書が再読み込みされ、以降の変換(`POST /api/convert`)に反映される |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ 再読み込みするまではファイルの変更が変換に反映されない(自動検知しない) |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 再読み込みに失敗しても直前に読み込んだ辞書で変換を続ける |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[応答本文]** |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 再読み込み失敗時の本文が`{"error":"辞書の再読み込みに失敗しました。以前の辞書を引き続き使用します"}`(`ReloadActuatorEndpoint.FAILURE_MESSAGE`。ファイルパス等の詳細を含まない) |  |  |  |  | ◯ |  |  |
| OU | OU-5 | **[セキュリティヘッダ(管理用ポート)]** |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ `Content-Security-Policy: default-src 'self'` |  |  |  |  |  |  | ◯ |
| OU | OU-5.2 | └ `X-Frame-Options: DENY` |  |  |  |  |  |  | ◯ |
| OU | OU-5.3 | └ `X-Content-Type-Options: nosniff` |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ReloadActuatorEndpointTest#managementServerListensOnLoopbackAddressOnly` — 管理用サーバのアドレス設定がループバック
- C02: `ReloadActuatorEndpointTest#reloadsOnManagementPortWithoutAuthenticationOrCsrfToken` — 管理用ポートで認証・CSRFトークンなしに204
- C03: `ReloadActuatorEndpointTest#reloadIsNotAvailableOnApplicationPort` — 本体ポートでは404
- C04: `ReloadActuatorEndpointDictionaryTest#reloadedDictionaryIsUsedForSubsequentConversions` — 辞書ファイルを書き換えても再読み込みまでは以前の辞書(`customerName`)で、`POST /actuator/reload`(204)後は新しい辞書(`clientName`)で変換
- C05: `ReloadActuatorEndpointDictionaryTest#failedReloadReturnsServerErrorAndKeepsPreviousDictionary` — 書き換え後に再読み込み(204)し、辞書ファイルを削除して再読み込みすると500と固定メッセージのJSON、変換は直前の辞書(`clientName`)のまま
- C06: `ReloadActuatorEndpointDictionaryTest#reloadDoesNotAcceptGetRequest` — 管理用ポートの`GET /actuator/reload`は4xx
- C07: `ReloadActuatorEndpointTest#securityFilterChainAlsoAppliesToTheManagementPort` — 管理用ポートの`POST /actuator/reload`が204で、応答に`SecurityConfig`のセキュリティヘッダ(CSP・X-Frame-Options・X-Content-Type-Options)が付く

## 3. 変換メモ・抜け漏れ/要確認事項
- 各`@Test`は単一のリクエストと単一の`assertEquals`のため1メソッド=1列(C07は1リクエストに対するステータスと3つのヘッダの確認で1列)。IN-1.1/IN-1.2はテストクラス共通の前提として全列に◯。
- C01は設定値(プロパティ)の確認のみで、実際にループバックアドレスでのみ待ち受けること(外部アドレスから接続できないこと、IN-2.4)は未検証。既定ポート8081(IN-1.3)はテストで上書きしているため未確認。
- 旧エンドポイント`/admin/reload`の確認(IN-2.3/OU-2.3)は、従来の`legacyAdminReloadEndpointIsRemoved`(CSRFトークンなしで403、エンドポイントの有無を判別できない)が本テストクラスから削除され、`SecurityConfigTest#legacyAdminReloadEndpointDoesNotExist`(MockMvc、CSRFトークン付きで404)へ移った。これにより従来の要確認事項は解消(エンドポイントの不在を直接確認できるようになった)。本PCLの行IN-2.3/OU-2.3は◯なしで残し、検証は`SecurityConfig`のPCL(C08)を参照。
- 再読み込みの副作用(OU-3.1)は今回追加したテストで解消(C04)。C02は従来どおりステータス204のみ。
- 再読み込み失敗時(IN-3.1/OU-2.4)と`GET`(IN-2.5)は今回追加したテストで解消(C05、C06)。READMEは失敗時のステータスを定めていないため、テストではステータスの区分(5xx/4xx)のみを確認し、実測値(失敗時500、`GET`は405)をPCLに記録した。失敗時は`GlobalApiExceptionHandler`(`@RestController`のみが対象)を経由せずActuatorの既定のエラー処理となり、本文は未確認(失敗時の期待ステータス・本文をREADMEに明記するかが未決だった)。再読み込みに失敗しても直前の辞書で変換を続けること(OU-3.3)は、`DictionaryHolder#reload`のJavadoc(新しい辞書を構築してから参照を差し替える)に基づく。
  - → 仕様を決定し実装(今回のテストで検証): `ReloadActuatorEndpoint#reload`は`WebEndpointResponse<ErrorResponse>`を返すよう変更し、`PhysicalNameConversionException`発生時はエラーレベルでログを出力したうえで500と`{"error":"辞書の再読み込みに失敗しました。以前の辞書を引き続き使用します"}`(ファイルパス等の詳細はログにのみ出力)を返す。C05はステータスがちょうど500であること(OU-2.6)と本文の完全一致(OU-4.1)を確認するよう強化された。旧行OU-2.4(5xxの区分のみ・要確認だった行)は「[仕様変更]」として◯を外して残した。ログ出力の内容はテストで未確認。
  - → 解消: 失敗時は500と`{"error": "..."}`を返すことが`web/README.md`に明記され(以前の辞書を引き続き使用することも記載)、C05で検証済み。旧行OU-2.4の要確認の表記も外した。
- DIFF_SYNC(差分反映): 列C04(`ReloadActuatorEndpointTest#legacyAdminReloadEndpointIsRemoved`、テスト削除)を削除。行の追加・削除、列の振り直しはなし。
- C04〜C06は新しいテストクラス`ReloadActuatorEndpointDictionaryTest`(実サーバ、`management.server.port=0`)。辞書ファイルを書き換えるため、`@DynamicPropertySource`で一時ファイルを`pnamegen.dictionary`に指定し(IN-1.4。設定プロパティ名を`pnamegen.web.dictionary-files`から変更。`docs/pcl/web/DictionaryConfiguration.md`参照)、各テストの前(`@BeforeEach`)に初期内容へ戻して再読み込み(204)する。テストクラス共通の前提IN-1.1/IN-1.2も◯とした。
- DIFF_SYNC(差分反映): 列C04〜C06(`ReloadActuatorEndpointDictionaryTest`)を追加。行IN-1.4(一時ファイルの辞書)、IN-3.2(辞書ファイルの書き換え+再読み込み)、OU-2.5(`GET`は4xx)、OU-3.2(再読み込みまで反映されない)、OU-3.3(失敗時は直前の辞書を維持)を追加し、IN-3.1・OU-2.4・OU-3.1の記述をテストの実態に合わせて具体化した(既存の列の振り直しはなし)。
- DIFF_SYNC(差分反映): 失敗時の応答の仕様決定に合わせ、列C05の◯をOU-2.4(「[仕様変更]」とした)からOU-2.6(ちょうど500)へ移し、行OU-2.6、OU-4(見出し)、OU-4.1(失敗時の本文)を追加した。対象クラスの行に関連クラス`ErrorResponse`を追記(列の追加・振り直しなし)。
- 意図的にテストしない項目: 非ループバックアドレスから管理用ポートへ到達できないこと(IN-2.4。テスト環境に別のネットワークインタフェース等の構成が必要なため)、既定の管理用ポート8081(IN-1.3。テストではポート衝突を避けるため上書きしており、既定値はapplication.ymlの記述のみ)。
- DIFF_SYNC(差分反映): 列C07(`securityFilterChainAlsoAppliesToTheManagementPort`)を追加し、行OU-5(見出し)、OU-5.1〜OU-5.3(管理用ポートの応答のセキュリティヘッダ)を追加した。C07により管理用ポート(子コンテキスト)にも`SecurityFilterChain`が適用され、204はCSRF対象外の設定によるものであることが確認できる(`SecurityConfig`のPCLのC17としても対応付け)。行OU-2.4と第3節から要確認の表記を除いた(行の削除・既存列の振り直しなし)。
- DIFF_SYNC(差分反映): 設定プロパティ名の変更(`pnamegen.web.dictionary-files` → `pnamegen.dictionary`)に合わせ、テストの`@TestPropertySource`・`@DynamicPropertySource`の指定が変わったため、上記の記載を更新した(行・列の追加・振り直しなし。テストの振る舞いに変更なし)。
