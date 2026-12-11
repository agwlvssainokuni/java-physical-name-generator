# PCL: ReloadActuatorEndpoint

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/ReloadActuatorEndpoint.java`, `web/src/main/resources/application.yml`(`management.server`・`management.endpoints`設定)
- テストクラス: `web/src/test/java/cherry/pnamegen/web/ReloadActuatorEndpointTest.java`, `web/src/test/java/cherry/pnamegen/web/ReloadActuatorEndpointDictionaryTest.java`
- モード: DIFF_SYNC(差分反映)
- 概要: Actuatorエンドポイント`reload`(`POST /actuator/reload`)で辞書を再読み込みする(成功時204)。管理用ポート(既定`127.0.0.1:8081`)でのみ公開し、アプリケーション本体のポートからは到達できない。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[管理用サーバ設定(テスト時)]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ `management.server.address`: application.ymlの値(`127.0.0.1`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ `management.server.port=0`・本体ポートともに空きポート(RANDOM_PORT) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ `management.server.port`: 既定値`8081`のまま |  |  |  |  |  |  |
| IN | IN-1.4 | └ 辞書: 一時ファイル(`顧客=customer`、`名=name`)を`@DynamicPropertySource`で指定し、各テスト前に初期内容へ戻して再読み込み |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[リクエスト(実HTTP、認証なし・CSRFトークンなし・ボディなし)]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 管理用ポートへ`POST /actuator/reload` |  | ◯ |  | ◯ | ◯ |  |
| IN | IN-2.2 | └ 本体ポートへ`POST /actuator/reload` |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 本体ポートへ`POST /admin/reload`(旧エンドポイント) |  |  |  |  |  |  |
| IN | IN-2.4 | └ ループバック以外のアドレスから管理用ポートへアクセス |  |  |  |  |  |  |
| IN | IN-2.5 | └ 管理用ポートへ`GET /actuator/reload` |  |  |  |  |  | ◯ |
| IN | IN-3 | **[再読み込み処理]** |  |  |  |  |  |  |
| IN | IN-3.1 | └ 辞書の再読み込みに失敗(辞書ファイルを削除してから`POST /actuator/reload`) |  |  |  |  | ◯ |  |
| IN | IN-3.2 | └ 辞書ファイルを書き換え(`顧客=client`)、管理用ポートへ`POST /actuator/reload` |  |  |  | ◯ | ◯ |  |
| OU | OU-1 | **[設定値]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ `management.server.address` = `127.0.0.1` | ◯ |  |  |  |  |  |
| OU | OU-2 | **[HTTPステータス]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 204 No Content |  | ◯ |  | ◯ | ◯ |  |
| OU | OU-2.2 | └ 404 Not Found |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ 403 Forbidden |  |  |  |  |  |  |
| OU | OU-2.4 | └ 再読み込み失敗時は5xx(実測500 Internal Server Error) [要確認] |  |  |  |  | ◯ |  |
| OU | OU-2.5 | └ 4xx(`GET`は受け付けない。実測405 Method Not Allowed) |  |  |  |  |  | ◯ |
| OU | OU-3 | **[副作用]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ 辞書が再読み込みされ、以降の変換(`POST /api/convert`)に反映される |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 再読み込みするまではファイルの変更が変換に反映されない(自動検知しない) |  |  |  | ◯ |  |  |
| OU | OU-3.3 | └ 再読み込みに失敗しても直前に読み込んだ辞書で変換を続ける |  |  |  |  | ◯ |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ReloadActuatorEndpointTest#managementServerListensOnLoopbackAddressOnly` — 管理用サーバのアドレス設定がループバック
- C02: `ReloadActuatorEndpointTest#reloadsOnManagementPortWithoutAuthenticationOrCsrfToken` — 管理用ポートで認証・CSRFトークンなしに204
- C03: `ReloadActuatorEndpointTest#reloadIsNotAvailableOnApplicationPort` — 本体ポートでは404
- C04: `ReloadActuatorEndpointDictionaryTest#reloadedDictionaryIsUsedForSubsequentConversions` — 辞書ファイルを書き換えても再読み込みまでは以前の辞書(`customerName`)で、`POST /actuator/reload`(204)後は新しい辞書(`clientName`)で変換
- C05: `ReloadActuatorEndpointDictionaryTest#failedReloadReturnsServerErrorAndKeepsPreviousDictionary` — 書き換え後に再読み込み(204)し、辞書ファイルを削除して再読み込みすると5xx、変換は直前の辞書(`clientName`)のまま
- C06: `ReloadActuatorEndpointDictionaryTest#reloadDoesNotAcceptGetRequest` — 管理用ポートの`GET /actuator/reload`は4xx

## 3. 変換メモ・抜け漏れ/要確認事項
- 各`@Test`は単一のリクエストと単一の`assertEquals`のため1メソッド=1列。IN-1.1/IN-1.2はテストクラス共通の前提として全列に◯。
- C01は設定値(プロパティ)の確認のみで、実際にループバックアドレスでのみ待ち受けること(外部アドレスから接続できないこと、IN-2.4)は未検証。既定ポート8081(IN-1.3)はテストで上書きしているため未確認。
- 旧エンドポイント`/admin/reload`の確認(IN-2.3/OU-2.3)は、従来の`legacyAdminReloadEndpointIsRemoved`(CSRFトークンなしで403、エンドポイントの有無を判別できない)が本テストクラスから削除され、`SecurityConfigTest#legacyAdminReloadEndpointDoesNotExist`(MockMvc、CSRFトークン付きで404)へ移った。これにより従来の[要確認]は解消(エンドポイントの不在を直接確認できるようになった)。本PCLの行IN-2.3/OU-2.3は◯なしで残し、検証は`SecurityConfig`のPCL(C08)を参照。
- 再読み込みの副作用(OU-3.1)は今回追加したテストで解消(C04)。C02は従来どおりステータス204のみ。
- 再読み込み失敗時(IN-3.1/OU-2.4)と`GET`(IN-2.5)は今回追加したテストで解消(C05、C06)。READMEは失敗時のステータスを定めていないため、テストではステータスの区分(5xx/4xx)のみを確認し、実測値(失敗時500、`GET`は405)をPCLに記録した。失敗時は`GlobalApiExceptionHandler`(`@RestController`のみが対象)を経由せずActuatorの既定のエラー処理となり、本文は未確認。[要確認: 失敗時の期待ステータス・本文をREADMEに明記するか]。再読み込みに失敗しても直前の辞書で変換を続けること(OU-3.3)は、`DictionaryHolder#reload`のJavadoc(新しい辞書を構築してから参照を差し替える)に基づく。
- DIFF_SYNC(差分反映): 列C04(`ReloadActuatorEndpointTest#legacyAdminReloadEndpointIsRemoved`、テスト削除)を削除。行の追加・削除、列の振り直しはなし。
- C04〜C06は新しいテストクラス`ReloadActuatorEndpointDictionaryTest`(実サーバ、`management.server.port=0`)。辞書ファイルを書き換えるため、`@DynamicPropertySource`で一時ファイルを`pnamegen.web.dictionary-files`に指定し(IN-1.4)、各テストの前(`@BeforeEach`)に初期内容へ戻して再読み込み(204)する。テストクラス共通の前提IN-1.1/IN-1.2も◯とした。
- DIFF_SYNC(差分反映): 列C04〜C06(`ReloadActuatorEndpointDictionaryTest`)を追加。行IN-1.4(一時ファイルの辞書)、IN-3.2(辞書ファイルの書き換え+再読み込み)、OU-2.5(`GET`は4xx)、OU-3.2(再読み込みまで反映されない)、OU-3.3(失敗時は直前の辞書を維持)を追加し、IN-3.1・OU-2.4・OU-3.1の記述をテストの実態に合わせて具体化した(既存の列の振り直しはなし)。
- 意図的にテストしない項目: 非ループバックアドレスから管理用ポートへ到達できないこと(IN-2.4。テスト環境に別のネットワークインタフェース等の構成が必要なため)、既定の管理用ポート8081(IN-1.3。テストではポート衝突を避けるため上書きしており、既定値はapplication.ymlの記述のみ)。
