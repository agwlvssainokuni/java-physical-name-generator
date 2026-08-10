# セキュリティテスト手順

`security-baseline`拡張が有効(要件定義時に選択)なため、適用対象ルールについて手動検証手順を示す。自動脆弱性スキャンツールの導入は各ユニットのNFR Requirementsにおいて「今後の課題」として本スコープ外とされている(`SECURITY-10`参照)。

## 対象ルールと検証内容

### SECURITY-04: HTTPセキュリティヘッダ(web)
- **検証方法**:
  ```bash
  java -jar web/build/libs/web-<version>.jar &
  curl -I http://localhost:8080/convert
  ```
- **期待結果**: レスポンスヘッダに以下が含まれる。
  - `Content-Security-Policy`
  - `Strict-Transport-Security`
  - `X-Frame-Options`
  - `Referrer-Policy`
- **実装箇所**: `web/src/main/java/cherry/pnamegen/web/SecurityConfig.java`

### SECURITY-05: 入力検証(web)
- **検証方法**:
  ```bash
  curl -X POST http://localhost:8080/api/convert \
    -H "Content-Type: application/json" \
    -d '{"input":"","case":""}'
  ```
- **期待結果**: HTTP 400が返り、Bean Validation(`@NotBlank`)によるエラー応答(`ErrorResponse`)が返却される。
- **実装箇所**: `web/src/main/java/cherry/pnamegen/web/ConvertRequest.java`、`GlobalApiExceptionHandler.java`

### SECURITY-09: エラーレスポンスのハードニング(web)
- **検証方法**: 存在しないエンドポイントや不正なリクエストに対し、スタックトレースや内部実装の詳細(クラス名、SQL、ファイルパス等)がレスポンスボディに含まれないことを確認する。
  ```bash
  curl -X POST http://localhost:8080/api/convert -H "Content-Type: application/json" -d '{"input":"顧客名","case":"invalidCase"}'
  ```
- **期待結果**: 簡潔なエラーメッセージのみが返り、内部の例外詳細は含まれない(詳細はSLF4Jログにのみ出力される)。
- **実装箇所**: `web/src/main/java/cherry/pnamegen/web/GlobalApiExceptionHandler.java`

### SECURITY-10: ソフトウェアサプライチェーン(全ユニット共通)
- **検証方法**:
  ```bash
  ./gradlew dependencies --configuration runtimeClasspath
  ```
- **確認内容**: 全モジュールの依存バージョンがルートの`dependencyManagement`ブロック(`build.gradle.kts`)で一元管理されており、バージョンの重複・不整合がないことを目視確認する。
- **既知の制約**: 自動脆弱性スキャン(OWASP Dependency-Check等)は未導入。導入する場合は別途Gradleプラグインの追加検討が必要(将来課題)。

### SECURITY-15: 例外処理とフェイルセーフ(core/web)
- **検証方法(core)**: 存在しない辞書ファイルパスを指定してcoreの`DictionarySources.fromPath`を呼び出し、`PhysicalNameConversionException`が非チェック例外としてスローされることを確認(既存テスト`DictionarySourcesTest`でカバー済み)。
- **検証方法(web、起動時fail-fast)**:
  ```bash
  # application.ymlのpnamegen.web.dictionary-filesに存在しないパスを設定して起動
  java -jar web/build/libs/web-<version>.jar --pnamegen.web.dictionary-files=/nonexistent/path.properties
  ```
- **期待結果**: アプリケーションはBean生成に失敗し、起動しない(異常を握りつぶして起動を継続しない)。

### CSRF保護(Spring Securityデフォルト機能、フォーム経路)
- **検証方法**: CSRFトークンなしで`POST /convert`にリクエストを送信する。
  ```bash
  curl -X POST http://localhost:8080/convert -d "inputText=顧客名&caseToken=camelCase"
  ```
- **期待結果**: HTTP 403(CSRFトークン欠如により拒否される)。一方、`/api/**`、`/admin/**`、`/actuator/**`はCSRF検証対象外(`ignoringRequestMatchers`)のため、CSRFトークンなしでも200が返る。

## 実行後のクリーンアップ
```bash
# バックグラウンド起動したwebプロセスを停止
kill %1
```
