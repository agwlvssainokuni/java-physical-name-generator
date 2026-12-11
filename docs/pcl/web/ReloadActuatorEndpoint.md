# PCL: ReloadActuatorEndpoint

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/ReloadActuatorEndpoint.java`, `web/src/main/resources/application.yml`(`management.server`・`management.endpoints`設定)
- テストクラス: `web/src/test/java/cherry/pnamegen/web/ReloadActuatorEndpointTest.java`
- モード: DIFF_SYNC(差分反映)
- 概要: Actuatorエンドポイント`reload`(`POST /actuator/reload`)で辞書を再読み込みする(成功時204)。管理用ポート(既定`127.0.0.1:8081`)でのみ公開し、アプリケーション本体のポートからは到達できない。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[管理用サーバ設定(テスト時)]** |  |  |  |
| IN | IN-1.1 | └ `management.server.address`: application.ymlの値(`127.0.0.1`) | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ `management.server.port=0`・本体ポートともに空きポート(RANDOM_PORT) | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ `management.server.port`: 既定値`8081`のまま |  |  |  |
| IN | IN-2 | **[リクエスト(実HTTP、認証なし・CSRFトークンなし・ボディなし)]** |  |  |  |
| IN | IN-2.1 | └ 管理用ポートへ`POST /actuator/reload` |  | ◯ |  |
| IN | IN-2.2 | └ 本体ポートへ`POST /actuator/reload` |  |  | ◯ |
| IN | IN-2.3 | └ 本体ポートへ`POST /admin/reload`(旧エンドポイント) |  |  |  |
| IN | IN-2.4 | └ ループバック以外のアドレスから管理用ポートへアクセス |  |  |  |
| IN | IN-2.5 | └ 管理用ポートへ`GET /actuator/reload` |  |  |  |
| IN | IN-3 | **[再読み込み処理]** |  |  |  |
| IN | IN-3.1 | └ 辞書の再読み込みに失敗(ファイル削除等) |  |  |  |
| OU | OU-1 | **[設定値]** |  |  |  |
| OU | OU-1.1 | └ `management.server.address` = `127.0.0.1` | ◯ |  |  |
| OU | OU-2 | **[HTTPステータス]** |  |  |  |
| OU | OU-2.1 | └ 204 No Content |  | ◯ |  |
| OU | OU-2.2 | └ 404 Not Found |  |  | ◯ |
| OU | OU-2.3 | └ 403 Forbidden |  |  |  |
| OU | OU-2.4 | └ 再読み込み失敗時のステータス |  |  |  |
| OU | OU-3 | **[副作用]** |  |  |  |
| OU | OU-3.1 | └ 辞書が再読み込みされ、以降の変換に反映される |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ReloadActuatorEndpointTest#managementServerListensOnLoopbackAddressOnly` — 管理用サーバのアドレス設定がループバック
- C02: `ReloadActuatorEndpointTest#reloadsOnManagementPortWithoutAuthenticationOrCsrfToken` — 管理用ポートで認証・CSRFトークンなしに204
- C03: `ReloadActuatorEndpointTest#reloadIsNotAvailableOnApplicationPort` — 本体ポートでは404

## 3. 変換メモ・抜け漏れ/要確認事項
- 各`@Test`は単一のリクエストと単一の`assertEquals`のため1メソッド=1列。IN-1.1/IN-1.2はテストクラス共通の前提として全列に◯。
- C01は設定値(プロパティ)の確認のみで、実際にループバックアドレスでのみ待ち受けること(外部アドレスから接続できないこと、IN-2.4)は未検証。既定ポート8081(IN-1.3)はテストで上書きしているため未確認。
- 旧エンドポイント`/admin/reload`の確認(IN-2.3/OU-2.3)は、従来の`legacyAdminReloadEndpointIsRemoved`(CSRFトークンなしで403、エンドポイントの有無を判別できない)が本テストクラスから削除され、`SecurityConfigTest#legacyAdminReloadEndpointDoesNotExist`(MockMvc、CSRFトークン付きで404)へ移った。これにより従来の[要確認]は解消(エンドポイントの不在を直接確認できるようになった)。本PCLの行IN-2.3/OU-2.3は◯なしで残し、検証は`SecurityConfig`のPCL(C08)を参照。
- 再読み込みの副作用(OU-3.1)はテスト未作成。ステータス204のみで、辞書内容が実際に再読み込みされたかは確認していない。
- 再読み込み失敗時(IN-3.1/OU-2.4)はテスト未作成。`GlobalApiExceptionHandler`は`@RestController`のみが対象のため、Actuatorの既定のエラー処理となる。[要確認: 失敗時の期待ステータス・本文]。`GET`(IN-2.5)は`@WriteOperation`のみのため受け付けない想定だがテスト未作成。
- DIFF_SYNC(差分反映): 列C04(`ReloadActuatorEndpointTest#legacyAdminReloadEndpointIsRemoved`、テスト削除)を削除。行の追加・削除、列の振り直しはなし。
