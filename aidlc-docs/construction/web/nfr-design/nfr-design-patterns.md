# NFR設計パターン(nfr-design-patterns.md) — Unit: web

## レジリエンスパターン

### Pattern: Fail-Fast(リトライなし)
起動時の辞書読み込み、リクエスト処理を含むweb全体を通じて、リトライは行わない。core/cliの方針と統一する(NFR Design Q1=A)。

## パフォーマンスパターン

### Pattern: キャッシュなし
変換結果のキャッシュは導入しない。coreの方針(NFR設計core Q2=A)と統一する(NFR Design Q2=A)。

## 論理コンポーネント構成の見直し(cli/web間のDRY)

### Pattern: coreへの共通ユーティリティ抽出
cli/webで重複していた以下の2つのロジックを、coreの公開ユーティリティとして抽出する(NFR Design Q3=A):

- **`DictionarySources.fromPath(Path): DictionarySource`**: 拡張子(`.properties`/`.csv`/`.tsv`)からファイル形式を判定し、対応する`DictionarySource`実装を生成するファクトリメソッド。cliの`DictionaryFileFormat`列挙型の役割をcoreに引き上げる
- **`CaseStyleTokens.resolve(String): Optional<CaseStyle>`**: 要件定義書の6種のケーススタイル表記(`camelCase`等)を`CaseStyle`に解決するユーティリティ。cliの`ConvertCommand.resolveCaseStyle`のロジックをcoreに引き上げる

これにより、cliはCode Generation時に、独自実装していた`DictionaryFileFormat`と`resolveCaseStyle`をcoreの共通ユーティリティ呼び出しに置き換えるリファクタリングを行う(webのCode Generationの一部として実施)。

## セキュリティパターン

### Pattern: Spring Securityのヘッダ専用構成
`SecurityFilterChain`Beanを1つ定義し、以下の構成とする(NFR Design Q4=A):
- `authorizeHttpRequests`: すべてのリクエストを`permitAll()`とする(認証は行わない、要件定義書NFR3.1と整合)
- `headers()`: CSP(`default-src 'self'`)、HSTS(`max-age=31536000; includeSubDomains`)、`X-Content-Type-Options: nosniff`、`X-Frame-Options: DENY`、`Referrer-Policy: strict-origin-when-cross-origin`を設定する(SECURITY-04)
- CSRF保護: フォーム送信(`POST /convert`)はSpring Securityの既定のCSRF保護の対象となる。Thymeleafの`th:action`を使ったフォームであれば、Spring Securityが自動的にCSRFトークンをhiddenフィールドに埋め込むため、追加の実装は不要とする

### Pattern: 統一エラーハンドリング(`@ControllerAdvice`)
JSON API向けの`@ControllerAdvice`(`@RestControllerAdvice`)を1つ定義し、Bean Validation例外・`PhysicalNameConversionException`等を捕捉して、常に`{"error": "<メッセージ>"}`形式・HTTP 400(または該当するステータス)を返す。WEB UI向けのハンドラは設けず、Spring Boot既定のエラーページ機構に委ねる(NFR-web-6と整合)。
