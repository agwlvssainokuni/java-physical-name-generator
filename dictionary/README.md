# 辞書ファイル

物理名変換用の辞書のサンプルです。業務に依存しない**共通辞書**と、業務ごとの**業務辞書**を組み合わせて使います。

| ファイル | 内容 | 見出し語数 |
|---|---|---:|
| [`common.properties`](common.properties) | 共通辞書(ID・区分・日時・金額・住所・監査項目・認証等の汎用語) | 328 |
| [`common-abbr.properties`](common-abbr.properties) | 共通辞書の略語版(`cd`・`no`・`kbn`・`flg`・`dt`・`amt`等の短縮形) | 133 |
| [`ec.properties`](ec.properties) | ECサイト(会員・商品・カート・決済・配送・ポイント) | 152 |
| [`sales.properties`](sales.properties) | 販売管理・購買・在庫管理(見積・受注・出荷・請求・入金・発注・仕入) | 176 |
| [`accounting.properties`](accounting.properties) | 会計・経理(勘定科目・仕訳・決算・債権債務・固定資産) | 200 |
| [`manufacturing.properties`](manufacturing.properties) | 生産管理・製造(品目・部品表・工程・製造指図・品質) | 187 |
| [`finance.properties`](finance.properties) | 金融・銀行・証券(口座・預金・融資・為替・約定) | 218 |
| [`hr.properties`](hr.properties) | 人事・組織(社員・所属・勤怠・休暇・給与・評価) | 215 |
| [`medical.properties`](medical.properties) | 医療・介護(患者・診療・処方・レセプト・介護保険) | 241 |
| [`realestate.properties`](realestate.properties) | 不動産(物件・間取り・賃料・契約・入居者) | 238 |
| [`reservation.properties`](reservation.properties) | 予約・宿泊・飲食(予約・客室・プラン・席・来店) | 179 |
| [`tech.properties`](tech.properties) | システム・技術(ジョブ・キュー・連携・ログ・認証) | 216 |

## 使い方

業務辞書を先に、共通辞書を後に指定します。複数の辞書を指定した場合は先に指定したものが優先されるため、
業務辞書の訳語(例: 医療の「予約=appointment」)が共通辞書の訳語(「予約=reservation」)より優先されます。

```sh
java -jar cli.jar --case snake_case \
    --dictionary dictionary/ec.properties \
    --dictionary dictionary/common.properties \
    input.txt
```

略語の命名規約(`customer_cd`・`order_dt`等)に合わせる場合は、略語版を共通辞書の前に指定します。

```sh
java -jar cli.jar --case snake_case \
    --dictionary dictionary/ec.properties \
    --dictionary dictionary/common-abbr.properties \
    --dictionary dictionary/common.properties \
    input.txt
```

WEBアプリケーションとMCPサーバでも、同じ`--dictionary`で同じ順序に指定します。カンマ区切りや、環境変数`PNAMEGEN_DICTIONARY`
(cli・web・mcp共通)でも指定できます。

```sh
java -jar web.jar \
    --dictionary=dictionary/ec.properties --dictionary=dictionary/common.properties

PNAMEGEN_DICTIONARY=dictionary/ec.properties,dictionary/common.properties java -jar web.jar
```

## 辞書の作り方

- 照合は最長一致です。構成要素の訳語の連結で済む語(「注文日時」=「注文」+「日時」)は登録せず、
  連結では不自然になる複合語(「郵便番号」=postal code、「日数」=days)だけを複合語として登録します。
- 業務辞書には、共通辞書と同じ訳語の語は載せません。業務によって訳語が変わる語(医療の「予約」、
  会計の「費用」等)だけを、業務辞書で上書きします。
- 業務辞書は、それぞれ共通辞書と組み合わせれば完結するように作っています。そのため、業務辞書どうしでは
  同じ語が重複していることがあります(販売管理と会計の「売掛金」等)。
- 訳語はサンプルです。自組織の命名規約や用語集に合わせて書き換えて使ってください。
