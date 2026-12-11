# 論理コンポーネント(logical-components.md) — Unit: web

## コンポーネント一覧

### WebDictionaryConfig(新規、`@Configuration`)
- **目的**: 起動時の辞書読み込みと`PhysicalNameConverter`のBean化
- **責務**: `application.yml`の`pnamegen.web.dictionary-files`を読み込み、各パスをcoreの`DictionarySources.fromPath`(NFR設計で新設)でDictionarySourceに変換し、`PhysicalNameConverter`をSingleton Beanとして公開する。いずれかのパスが不正な場合は起動失敗(BR-web-2)

### ConvertFormController(Thymeleaf)
- **目的**: WEB UIフォーム画面の提供
- **責務**: `GET /convert`(空フォーム表示)、`POST /convert`(変換して結果を含む画面を再表示)、`POST /convert/download`(同じ入力で変換しファイルダウンロードとして返す)

### ConvertApiController(JSON API)
- **目的**: `POST /api/convert`の提供
- **責務**: `ConvertRequest`を受け取り、Bean Validationで検証後、`PhysicalNameConverter`を呼び出し`ConvertResponse`を返す

### AdminReloadController(新規、本命の実装)
- **目的**: 辞書リロードの実運用手段
- **責務**: `POST /admin/reload`を受け付け、`PhysicalNameConverter#reload()`を呼び出す(NFR Requirements Q3、無認証)

### ReloadActuatorEndpoint(新規、参考実装)
- **目的**: Spring Boot Actuatorのカスタムエンドポイント実装方法の確認用
- **責務**: `@Endpoint(id = "reload")`として、Actuatorの仕組み経由で`PhysicalNameConverter#reload()`を呼び出す。実運用では`AdminReloadController`を使用し、こちらは参考実装と位置づける

### GlobalApiExceptionHandler(新規、`@RestControllerAdvice`)
- **目的**: JSON APIのエラーレスポンス統一
- **責務**: Bean Validation例外、`PhysicalNameConversionException`等を捕捉し、`ErrorResponse`(`{"error": "..."}`)とHTTPステータスを返す。SLF4Jで詳細ログも記録する(NFR-web-6, NFR-web-8)

### SecurityConfig(新規、`@Configuration`)
- **目的**: HTTPセキュリティヘッダの付与
- **責務**: `SecurityFilterChain`Beanで全リクエストを`permitAll`とし、レスポンスヘッダ(CSP/HSTS等)を設定する(NFR設計セキュリティパターン参照)

## coreへの新規追加コンポーネント(cli/web間のDRY、NFR Design Q3)

### DictionarySources(新規、`cherry.pnamegen.core.dictionary`パッケージ、公開ユーティリティ)
- **目的**: ファイルパスの拡張子から適切な`DictionarySource`実装を生成する
- **責務**: `.properties`→`PropertiesDictionarySource`、`.csv`→`CsvDictionarySource`、`.tsv`→`TsvDictionarySource`、それ以外は例外をスローする

### CaseStyleTokens(新規、`cherry.pnamegen.core`パッケージ、公開ユーティリティ)
- **目的**: 要件定義書の6種のケーススタイル表記文字列を`CaseStyle`に解決する
- **責務**: `camelCase`等の文字列を対応する`CaseStyle`列挙子に変換する。不正な文字列には`Optional.empty()`を返す

cliは、Code Generation(web)の一部として、独自実装していた`DictionaryFileFormat`/`ConvertCommand.resolveCaseStyle`をこれらのcoreユーティリティ呼び出しに置き換えるリファクタリングを行う。

## 更新されたコンポーネント依存関係

```mermaid
flowchart TD
    CFC["ConvertFormController"]
    CAC["ConvertApiController"]
    ARC["AdminReloadController"]
    RAE["ReloadActuatorEndpoint"]
    WDC["WebDictionaryConfig"]
    SC["SecurityConfig"]
    GEH["GlobalApiExceptionHandler"]
    PNC["core: PhysicalNameConverter(Bean)"]
    DS["core: DictionarySources"]
    CST["core: CaseStyleTokens"]

    WDC -->|起動時に生成| PNC
    WDC --> DS
    CFC --> PNC
    CFC --> CST
    CAC --> PNC
    CAC --> CST
    CAC -.->|エラー時| GEH
    ARC --> PNC
    RAE --> PNC
```

### テキスト代替表現
```
WebDictionaryConfig --起動時に生成--> core: PhysicalNameConverter(Bean)
WebDictionaryConfig --利用--> core: DictionarySources
ConvertFormController --> core: PhysicalNameConverter, core: CaseStyleTokens
ConvertApiController --> core: PhysicalNameConverter, core: CaseStyleTokens
ConvertApiController --エラー時--> GlobalApiExceptionHandler
AdminReloadController --> core: PhysicalNameConverter
ReloadActuatorEndpoint --> core: PhysicalNameConverter
```
