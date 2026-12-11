# pnamegen-web

日本語論理名を物理名に変換するWEB UI(Thymeleaf)およびJSON APIを提供するSpring Bootアプリケーションです。

## ビルドと起動

```sh
./gradlew :web:bootJar
java -jar web/build/libs/web.jar \
    --dictionary=/path/to/basic.properties --dictionary=/path/to/extra.csv
```

辞書ファイルの指定方法はcli([`cli/README.md`](../cli/README.md))と共通です。先に指定した辞書ほど優先されます。

| 指定方法 | 例 |
|---|---|
| コマンドライン引数(複数回指定) | `--dictionary=a.properties --dictionary=b.csv`(`--dictionary a.properties`の形式も可) |
| コマンドライン引数(カンマ区切り) | `--dictionary=a.properties,b.csv` |
| 環境変数 | `PNAMEGEN_DICTIONARY=a.properties,b.csv` |
| システムプロパティ・設定ファイル | `-Dpnamegen.dictionary=a.properties,b.csv`、`application.yml`の`pnamegen.dictionary` |

コマンドライン引数で指定した場合は、環境変数の指定より優先されます(Spring Bootの設定の優先順位に従います)。
各パスの前後の空白は除き、空の要素は無視します。

辞書ファイルを1つも指定しない場合、すべての日本語はローマ字フォールバックで変換されます。指定した辞書ファイルが存在しない、または形式(`.properties`/`.csv`/`.tsv`)がサポート対象外の場合、アプリケーションは起動に失敗します。

## エンドポイント一覧

| メソッド | パス | 説明 |
|---|---|---|
| GET | `/convert` | WEB UIフォーム画面の表示 |
| POST | `/convert` | フォーム送信、結果を画面表示 |
| POST | `/convert/download` | フォームと同じ入力で変換し、結果をファイルダウンロード |
| POST | `/api/convert` | JSON API。リクエスト例: `{"input":"顧客名","case":"camelCase"}` |
| POST | `/actuator/reload` | 辞書の再読み込み(成功時は`204 No Content`)。**管理用ポート(既定: `127.0.0.1:8081`)でのみ提供** |

いずれのエンドポイントも認証は不要です(社内利用ツールを想定)。

辞書の再読み込みは、アプリケーション本体(既定: `8080`)とは別の管理用ポートで、ループバックアドレスでのみ受け付けます。そのため、サーバ上からのみ実行でき、外部からは到達できません。

```sh
# サーバ上で実行する
curl -X POST http://localhost:8081/actuator/reload
```

再読み込みに失敗した場合(辞書ファイルが存在しない、UTF-8として解釈できない等)は、`500`と次のJSONで応答し、以前の辞書を引き続き使用します。失敗の詳細(ファイルパス等)はサーバのログにのみ出力します。

```json
{"error": "辞書の再読み込みに失敗しました。以前の辞書を引き続き使用します"}
```

### JSON APIのエラーレスポンス

エラー時は、次の形式のJSONで応答します。

```json
{"error": "case: 不正なケーススタイルです(camelCase/CamelCase/snake_case/SNAKE_CASE/kebab-case/KEBAB-CASEのいずれかを指定してください)"}
```

| ステータス | 原因 |
|---|---|
| 400 | 入力の誤り(`input`・`case`の欠落または空、`input`が1,000文字を超える、不正なケーススタイル、JSONとして解釈できないリクエストボディ)。`input`・`case`が欠落・空・空白のみの場合は`必須項目です`、`case`が不正な値の場合は`不正なケーススタイルです(...)`を返します |
| 413 | リクエストボディが64KBを超える |
| 500 | サーバ側の障害(辞書の読み込み失敗等)。詳細はレスポンスに含めず、サーバのログにのみ出力します |

### 入力の上限

形態素解析による処理時間や、リクエストの読み込みによるメモリ消費を抑えるため、次の上限を設けています。

| 対象 | 上限 |
|---|---|
| JSON APIの論理名(`input`) | 1,000文字 |
| JSON APIのリクエストボディ | 64KB(チャンク転送の場合も含む) |
| WEB UIフォームの入力欄 | 全体で100,000文字 |

- 文字数はJavaの`char`(UTF-16のコード単位)で数えます。絵文字や一部の拡張漢字(`𠮷`等)は1文字で2と数えます。上限は処理量を抑えるための目安です。
- WEB UIフォームの送信全体の大きさには、Tomcatの既定の上限(2MB)が適用されます(100,000文字の上限のほうが先に作用します)。
- WEB UIの入力欄の空行は、区切り文字のみの行になります(入力と出力の行を1対1に対応させるため)。変換結果(画面表示・ダウンロード)の改行コードは、サーバのOSに関わらずLFです。
- WEB UIで「ダウンロード」を押した際に入力エラーがある場合は、ファイルを返さず、入力内容を保持したフォーム画面にエラーメッセージを表示します。

クライアント側の誤り(4xx)はdebugレベル、サーバ側の障害(5xx)はerrorレベル(スタックトレース付き)でログに出力します。

## `application.yml`設定例

```yaml
pnamegen:
  dictionary:
    - /path/to/basic.properties
    - /path/to/extra.csv

management:
  server:
    port: 8081           # 管理用ポート(既定値)
    address: 127.0.0.1   # ループバックアドレスでのみ待ち受ける(既定値)
  endpoints:
    web:
      exposure:
        include: reload
```

## セキュリティ

Spring Securityを、認証機能は無効化(`permitAll`)した上でHTTPセキュリティヘッダ(CSP、X-Frame-Options、X-Content-Type-Options、Referrer-Policy等)付与のためだけに使用しています。WEB UIフォームはCSRF保護の対象ですが、JSON API・Actuatorエンドポイント(`/api/**`, `/actuator/**`)はCSRF対象外です。これらの設定は管理用ポートにも適用されます。

HSTS(`Strict-Transport-Security`)はHTTPSのリクエストにのみ付与されます。TLSをリバースプロキシで終端する構成では、プロキシが`X-Forwarded-Proto`を付与し、アプリケーション側で`server.forward-headers-strategy: native`(または`framework`)を設定してください。HTTPのみで運用する場合、HSTSは送出されません。
