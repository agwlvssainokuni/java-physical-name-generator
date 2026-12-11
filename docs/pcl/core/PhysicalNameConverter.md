# PCL: PhysicalNameConverter

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/PhysicalNameConverter.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/PhysicalNameConverterTest.java`, `core/src/test/java/cherry/pnamegen/core/PhysicalNameConverterPropertyTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: 日本語論理名を、辞書照合(最長一致)→単語分割→英訳/ローマ字/ASCII翻字→ケース整形の順で物理名に変換するcoreモジュールの入口。1行形式(`convertLine`/`convertLines`)の出力と辞書の明示的リロードも提供する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[辞書の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ サンプル辞書(顧客→customer, 名→name, 注文→order, 日時→`date time`, ID→ID) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 辞書なし(`DictionarySource`の空リスト) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-1.3 | └ 初期は空のソース、途中で`検索→search`を追加してから`reload()` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[呼び出すメソッド]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `convert(input, style)` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ `convertLine(logicalName, style, delimiter)` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ `convertLines(Stream, style, delimiter)` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ `reload()` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[論理名の構成]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ **[辞書にヒットする語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1.1 |  └ 辞書語のみ(`顧客名`, `注文日時`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-3.1.2 |  └ 英訳が複数語の辞書語を含む(`日時`→`date time`) |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.2 | └ **[辞書にない日本語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2.1 |  └ 辞書にない日本語のみ(`検索`, `検索機能`, `取引先担当者`) |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.2.2 |  └ 助詞を含む(`商品の価格`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2.3 |  └ 辞書語と辞書にない日本語の混在(`顧客最終更新日時`) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ **[空白・記号]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3.1 |  └ 括弧・中黒(`単価(円)`, `データ・ベース`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3.2 |  └ ピリオド・スラッシュで区切った英字(`user.id`, `TCP/IP`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3.3 |  └ 空白・ハイフンで区切った辞書語(`顧客 注文-ID`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3.4 |  └ 区切り文字のみ(`（）・`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ **[ASCII以外の英字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4.1 |  └ アクセント付きラテン文字(`café`, `Zürich駅`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4.2 |  └ ギリシャ文字(`α係数`, `ΔT`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4.3 |  └ キリル文字(`Москва支店`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ **[空文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5.1 |  └ 空文字列(`""`、`convertLines`では要素の1つとして) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-3.6 | └ **[ランダム生成(jqwik)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6.1 |  └ 日本語のみ1〜8文字(ひらがな・カタカナ・小書き・半角カナ・濁点・長音・中黒・漢字・拡張漢字`𠮷`・互換漢字`﨑`・`々〆〇`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.6.2 |  └ 日本語/英数字(全角・半角・ラテン拡張・ギリシャ・キリル・ハングル・合字)/空白・記号を1〜6個連結 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[ケーススタイル]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `LOWER_CAMEL_CASE` | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |
| IN | IN-4.2 | └ `UPPER_CAMEL_CASE` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ `SNAKE_CASE` |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ |  |  | ◯ | ◯ |
| IN | IN-4.4 | └ `SCREAMING_SNAKE_CASE` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ `KEBAB_CASE` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.6 | └ `SCREAMING_KEBAB_CASE` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[区切り文字(delimiter)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ `,` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-5.2 | └ タブ(`\t`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1 | **[`convert`の戻り値(物理名)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ **[辞書語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1.1 |  └ 英訳を指定ケースで連結(`customerName`/`CustomerName`/`customer_name`/`CUSTOMER_NAME`/`customer-name`/`CUSTOMER-NAME`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1.2 |  └ 複数語の英訳が単語ごとに分かれる(`orderDateTime`) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ **[辞書にない日本語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.1 |  └ ローマ字にフォールバック(`kensaku`) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.2 |  └ 形態素単位で単語に分かれる(`kensakuKinou`, `torihikisaki_tantousha`) |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.3 |  └ 助詞が除去され区切りになる(`shouhin_kakaku`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.4 |  └ 辞書の英訳とローマ字が混在(`customerSaishuuKoushinDateTime`) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ **[空白・記号]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3.1 |  └ 空白・記号は出力から除去され単語境界になる(`tanka_en`, `deeta_beesu`, `user_id`, `tcp_ip`, `customerOrderId`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ **[ASCII以外の英字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4.1 |  └ ASCIIに翻字(`cafe`, `zurich_eki`, `moskva_shiten`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4.2 |  └ ギリシャ文字は名前の単語に置換(`alpha_keisuu`, `deltaT`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ **[空の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5.1 |  └ 空文字列を返す(区切り文字のみ/空入力) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ **[不変条件(プロパティ)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6.1 |  └ `[a-z0-9]*(_[a-z0-9]+)*`に一致(記号・非ASCIIを含まない) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.6.2 |  └ `[a-z]*(_[a-z]+)*`に一致(英小文字のみ) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[`convertLine`/`convertLines`の戻り値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `論理名+区切り文字+物理名`の1行(`顧客名,customerName`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 空の論理名は区切り文字のみの行(`\t`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 入力と同じ順序・同じ要素数の行の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[辞書リロード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ リロード前は旧辞書(空)で変換される(`kensaku`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ リロード後は追加したエントリが反映される(`search`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `PhysicalNameConverterTest#convertsDictionaryMatchedWordsToAllSixCaseStyles`（LOWER_CAMEL_CASE）— `顧客名`をLOWER_CAMEL_CASEで変換
- C02: `PhysicalNameConverterTest#convertsDictionaryMatchedWordsToAllSixCaseStyles`（UPPER_CAMEL_CASE）— `顧客名`をUPPER_CAMEL_CASEで変換
- C03: `PhysicalNameConverterTest#convertsDictionaryMatchedWordsToAllSixCaseStyles`（SNAKE_CASE）— `顧客名`をSNAKE_CASEで変換
- C04: `PhysicalNameConverterTest#convertsDictionaryMatchedWordsToAllSixCaseStyles`（SCREAMING_SNAKE_CASE）— `顧客名`をSCREAMING_SNAKE_CASEで変換
- C05: `PhysicalNameConverterTest#convertsDictionaryMatchedWordsToAllSixCaseStyles`（KEBAB_CASE）— `顧客名`をKEBAB_CASEで変換
- C06: `PhysicalNameConverterTest#convertsDictionaryMatchedWordsToAllSixCaseStyles`（SCREAMING_KEBAB_CASE）— `顧客名`をSCREAMING_KEBAB_CASEで変換
- C07: `PhysicalNameConverterTest#splitsMultiWordTargetTermAcrossWords` — `注文日時`→`orderDateTime`
- C08: `PhysicalNameConverterTest#fallsBackToRomajiForUnknownJapaneseWord` — `検索`→`kensaku`
- C09: `PhysicalNameConverterTest#splitsUnknownJapaneseIntoWordsByMorpheme`（`検索機能`）— →`kensakuKinou`
- C10: `PhysicalNameConverterTest#splitsUnknownJapaneseIntoWordsByMorpheme`（`取引先担当者`）— →`torihikisaki_tantousha`
- C11: `PhysicalNameConverterTest#splitsUnknownJapaneseIntoWordsByMorpheme`（`商品の価格`）— →`shouhin_kakaku`
- C12: `PhysicalNameConverterTest#splitsUnknownJapaneseIntoWordsByMorpheme`（`顧客最終更新日時`）— 辞書語と形態素分割語の混在
- C13: `PhysicalNameConverterTest#treatsSpacesAndSymbolsAsWordBoundaries`（`単価(円)`）— →`tanka_en`
- C14: `PhysicalNameConverterTest#treatsSpacesAndSymbolsAsWordBoundaries`（`データ・ベース`）— →`deeta_beesu`
- C15: `PhysicalNameConverterTest#treatsSpacesAndSymbolsAsWordBoundaries`（`user.id`）— →`user_id`
- C16: `PhysicalNameConverterTest#treatsSpacesAndSymbolsAsWordBoundaries`（`TCP/IP`）— →`tcp_ip`
- C17: `PhysicalNameConverterTest#treatsSpacesAndSymbolsAsWordBoundaries`（`顧客 注文-ID`）— →`customerOrderId`
- C18: `PhysicalNameConverterTest#convertsNonAsciiLettersToAsciiWords`（`café`）— →`cafe`
- C19: `PhysicalNameConverterTest#convertsNonAsciiLettersToAsciiWords`（`Zürich駅`）— →`zurich_eki`
- C20: `PhysicalNameConverterTest#convertsNonAsciiLettersToAsciiWords`（`α係数`）— →`alpha_keisuu`
- C21: `PhysicalNameConverterTest#convertsNonAsciiLettersToAsciiWords`（`ΔT`）— →`deltaT`
- C22: `PhysicalNameConverterTest#convertsNonAsciiLettersToAsciiWords`（`Москва支店`）— →`moskva_shiten`
- C23: `PhysicalNameConverterTest#separatorOnlyInputProducesEmptyName` — `（）・`→空文字列
- C24: `PhysicalNameConverterTest#convertLineAppendsPhysicalNameAfterDelimiter` — `顧客名`,`,`→`顧客名,customerName`
- C25: `PhysicalNameConverterTest#convertLineOfEmptyNameIsDelimiterOnly` — 空の論理名→`\t`
- C26: `PhysicalNameConverterTest#convertLinesKeepsOrderAndCount` — 3要素(空要素を含む)の順序・件数保持
- C27: `PhysicalNameConverterTest#emptyInputReturnsEmptyString` — 空入力→空文字列
- C28: `PhysicalNameConverterTest#reloadPicksUpChangesFromDictionarySource` — リロード前後で変換結果が変わる(順序依存のシナリオのため1列)
- C29: `PhysicalNameConverterPropertyTest#mixedInputProducesAsciiIdentifierWithoutSymbols`（jqwik @Property）— 混在入力でも記号のないASCII識別子
- C30: `PhysicalNameConverterPropertyTest#japaneseOnlyInputProducesAsciiIdentifier`（jqwik @Property）— 日本語のみの入力は英小文字のみの識別子

## 3. 変換メモ・抜け漏れ/要確認事項
- 列分割: `convertsDictionaryMatchedWordsToAllSixCaseStyles`はケーススタイルごと(C01〜C06)、`splitsUnknownJapaneseIntoWordsByMorpheme`・`treatsSpacesAndSymbolsAsWordBoundaries`・`convertsNonAsciiLettersToAsciiWords`は入力値の`assertEquals`ごとに列を分割した。`reloadPicksUpChangesFromDictionarySource`(C28)はリロード前の結果確認→ソース差し替え→`reload()`→再変換という後続ステップが前ステップに依存するシナリオのため1列にまとめた。`convertLinesKeepsOrderAndCount`(C26)は1回の`assertEquals`でリスト全体を検証しているため1列とした。
- C29・C30はjqwikのプロパティベーステスト(入力はランダム生成、既定1000回試行)。INはジェネレータの入力ドメイン、OUは不変条件(正規表現への一致)のみで、個々の変換結果の妥当性(読み・訳の正しさ)は確認していない。
- ケーススタイルの偏り: UPPER_CAMEL/SCREAMING_SNAKE/KEBAB/SCREAMING_KEBABは辞書語のみの入力(C02, C04〜C06)でしか確認していない。ローマ字・翻字語・数字を含む単語との組み合わせは未網羅(ケース整形自体は`CaseFormatter`のテスト側の責務)。
- [要確認] 既知の不具合(未修正): ひらがなのみの語が助詞除去で壊れる(例: `てがみ`→`mi`、`にもつ`→`motsu`、`ほんや`→`hon`)。C30はひらがなを含む入力を生成するが形式(`[a-z]*(_[a-z]+)*`)しか検査しないため検出できない。期待値を定めたテストがなく未網羅。
- [要確認] 既知の不具合(未修正): 数字で始まる物理名(例: `3月`→`3Tsuki`)や予約語(例: `class`)がそのまま出力される。C29の不変条件`[a-z0-9]*(...)`は先頭の数字を許容しており、識別子として妥当か(先頭数字・予約語の扱い)の仕様・テストがない。
- 未網羅: `reload()`のアトミック性(並行する`convert`が差し替え前後いずれかの完全な辞書を参照する)・スレッドセーフ性(Javadocに記載)を検証するテストがない。
- 未網羅: `convertLines`の遅延評価(Javadocに記載)を検証するテストがない。C26は`toList()`で終端操作した結果のみ確認。
- 未網羅: 複数の`DictionarySource`を渡した場合(優先順位・重複時の扱い)、全角/半角の表記揺れで辞書にヒットするケース(例: `ＩＤ`→辞書`ID`)は本クラスのテストでは確認していない(`lookup`パッケージ側のテストで確認されている可能性あり)。
- 未網羅: Kuromoji/ICU4Jの初期化失敗時に`PhysicalNameConversionException`が伝播する経路は、本クラス経由でのテストがない。
