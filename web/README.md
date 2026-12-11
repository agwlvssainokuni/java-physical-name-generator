# pnamegen-web

日本語論理名を物理名に変換するWEB UI(Thymeleaf)およびJSON APIを提供するSpring Bootアプリケーションです。

## ビルドと起動

```sh
./gradlew :web:bootJar
java -jar web/build/libs/web.jar \
    --pnamegen.web.dictionary-files=/path/to/basic.properties,/path/to/extra.csv
```

辞書ファイルを1つも指定しない場合、すべての日本語はローマ字フォールバックで変換されます。指定した辞書ファイルが存在しない、または形式(`.properties`/`.csv`/`.tsv`)がサポート対象外の場合、アプリケーションは起動に失敗します。

## エンドポイント一覧

| メソッド | パス | 説明 |
|---|---|---|
| GET | `/convert` | WEB UIフォーム画面の表示 |
| POST | `/convert` | フォーム送信、結果を画面表示 |
| POST | `/convert/download` | フォームと同じ入力で変換し、結果をファイルダウンロード |
| POST | `/api/convert` | JSON API。リクエスト例: `{"input":"顧客名","case":"camelCase"}` |
| POST | `/actuator/reload` | 辞書の再読み込み(成功時は`204 No Content`) |

いずれのエンドポイントも認証は不要です(社内利用ツールを想定)。

## `application.yml`設定例

```yaml
pnamegen:
  web:
    dictionary-files:
      - /path/to/basic.properties
      - /path/to/extra.csv

management:
  endpoints:
    web:
      exposure:
        include: reload
```

## セキュリティ

Spring Securityを、認証機能は無効化(`permitAll`)した上でHTTPセキュリティヘッダ(CSP、X-Frame-Options、X-Content-Type-Options、Referrer-Policy等)付与のためだけに使用しています。WEB UIフォームはCSRF保護の対象ですが、JSON API・Actuatorエンドポイント(`/api/**`, `/actuator/**`)はCSRF対象外です。
