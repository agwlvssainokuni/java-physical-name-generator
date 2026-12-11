# 業務ロジックサマリー(business-logic-summary.md) — Unit: web

## 生成したアプリケーションコード

### プロジェクト構造
- `settings.gradle.kts`に`web`を追記
- `web/build.gradle.kts`(Spring Boot Web/Thymeleaf/Validation/Security/Actuator、core依存、JPMS対応)

### cherry.pnamegen.web(単一パッケージ)
- `PnamegenWebApplication`(Spring Bootエントリポイント)
- `WebProperties`(`@ConfigurationProperties`、`pnamegen.web.dictionary-files`)
- `WebDictionaryConfig`(起動時の辞書読み込み、`PhysicalNameConverter`のBean化。BR-web-1〜BR-web-3)
- `ConvertFormModel`、`ConvertRequest`、`ConvertResponse`、`ErrorResponse`
- `ConvertFormController`(`GET/POST /convert`、`POST /convert/download`)
- `ConvertApiController`(`POST /api/convert`)
- `AdminReloadController`(`POST /admin/reload`、本命の実装)
- `ReloadActuatorEndpoint`(`POST /actuator/reload`、参考実装)
- `GlobalApiExceptionHandler`(`@RestControllerAdvice`、RestController群のみに適用)
- `SecurityConfig`(`permitAll`+ヘッダ、`/api,/admin,/actuator`はCSRF対象外)
- `module-info.java`(形骸上)
- `application.yml`、`convert.html`(Thymeleaf)

## 手動での動作確認(実装中に実施)
`bootJar`を実際に起動し、以下をすべて確認した:
- WEB UIフォーム: CSRFトークンの自動挿入、変換結果表示(`顧客名,customer_name` 等)、セキュリティヘッダ(CSP/X-Frame-Options/X-Content-Type-Options/Referrer-Policy)の付与を確認
- ダウンロード: `Content-Disposition: attachment`での取得を確認
- JSON API: 正常系・バリデーションエラー(400)・不正case値(400)を確認
- `POST /admin/reload`・`POST /actuator/reload`: いずれも無認証で200/204を返し、辞書の再読み込みが実際の変換結果に反映されることを確認(リロード前後で`検索`→`kensaku`から`検索`→`search`に変化)
- 存在しない辞書ファイル指定時、アプリケーションが起動失敗する(fail-fast、終了コード1)ことを確認

## 実装中に発見・修正した問題

### 1. Spring Security の既定CSRF保護がJSON APIをブロック
`SecurityFilterChain`で`permitAll`にしても、Spring Securityの既定のCSRF保護はPOSTリクエスト全般に適用されるため、`/api/convert`・`/admin/reload`・`/actuator/reload`が403 Forbiddenになった。`csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/admin/**", "/actuator/**"))`でAPI/管理系エンドポイントをCSRF対象外にして解決した(WEB UIフォームはCSRF保護の対象のまま)。

### 2. Spring Boot 4.1でのMockMvcテストサポートのモジュール移動
`@AutoConfigureMockMvc`が`org.springframework.boot.test.autoconfigure.web.servlet`から`org.springframework.boot.webmvc.test.autoconfigure`パッケージへ、`spring-boot-webmvc-test`という新設モジュールへ移動していた(Spring Boot 4.xでのモジュール細分化)。`spring-boot-starter-test`だけでは提供されないため、明示的に依存を追加した。

### 3. ダウンロードレスポンスの文字コード未指定バグ
`ResponseEntity`の`Content-Type`を`MediaType.TEXT_PLAIN`(charset未指定)としていたため、日本語を含むダウンロード内容が文字化けする実バグがあった(テストで発覚)。`new MediaType("text", "plain", StandardCharsets.UTF_8)`に修正した。

## テスト

### 例示ベーステスト(JUnit 5、`@SpringBootTest`+`MockMvc`) — 11件
`ConvertFormControllerTest`(4件)、`ConvertApiControllerTest`(3件)、`AdminReloadControllerTest`(1件)、`ConvertFormControllerLogicTest`(3件、Springコンテキストなしの直接テスト)

### プロパティベーステスト(jqwik) — 限定適用 1件
`ConvertFormControllerPropertyTest`: 出力行フォーマットの不変条件(BR-web-6)。Springコンテキストを使わず、`ConvertFormController`を直接インスタンス化してテストする(core側の`CaseStyleTokensPropertyTest`と合わせて、NFR設計で決定した限定適用範囲をカバーする)

## テスト結果
`./gradlew build`を実行し、プロジェクト全体で**74件**(core 53件、cli 9件、web 12件)全テストが成功することを確認した。
