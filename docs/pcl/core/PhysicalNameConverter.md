# PCL: PhysicalNameConverter

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/PhysicalNameConverter.java`、`core/src/main/java/cherry/pnamegen/core/ConversionResult.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/PhysicalNameConverterTest.java`, `core/src/test/java/cherry/pnamegen/core/PhysicalNameConverterPropertyTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C30)、DIFF_SYNC(C31〜C37を追加)、DIFF_SYNC(C38〜C40を追加)、DIFF_SYNC(要確認事項の解消。列の追加なし)、DIFF_SYNC(C41〜C47を追加)
- 概要: 日本語論理名を、辞書照合(最長一致)→単語分割→英訳/ローマ字/ASCII翻字→ケース整形の順で物理名に変換するcoreモジュールの入口。1行形式(`convertLine`/`convertLines`)の出力、変換結果の内訳(`convertWithDetails`。各部分が辞書・ローマ字・英数字のどれに由来するかと、辞書にない語の一覧)、辞書の明示的リロードも提供する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 | C35 | C36 | C37 | C38 | C39 | C40 | C41 | C42 | C43 | C44 | C45 | C46 | C47 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[辞書の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ サンプル辞書(顧客→customer, 名→name, 注文→order, 日時→`date time`, ID→ID) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 辞書なし(`DictionarySource`の空リスト) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 初期は空のソース、途中で`検索→search`を追加してから`reload()` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 複数ソース(1つ目`名→title`、2つ目`顧客→customer`,`名→name`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 辞書(商品→product, 価格→price) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2 | **[呼び出すメソッド]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `convert(input, style)` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ `convertLine(logicalName, style, delimiter)` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ `convertLines(Stream, style, delimiter)` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ `reload()` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ `convertLines`の戻り値に終端操作(`toList()`)を行う前後で、入力Streamから取り出された要素数を`peek`で数える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ `convertWithDetails(input, style)` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ `convertWithDetails(input, style).unregisteredTerms()` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[論理名の構成]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ **[辞書にヒットする語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1.1 |  └ 辞書語のみ(`顧客名`, `注文日時`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.1.2 |  └ 英訳が複数語の辞書語を含む(`日時`→`date time`) |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.1.3 |  └ 全角表記の辞書語を含む(`顧客ＩＤ`、辞書は半角`ID`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1.4 |  └ 辞書語の間に助詞(`商品の価格`、`商品`・`価格`が辞書語) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ **[辞書にない日本語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2.1 |  └ 辞書にない日本語のみ(`検索`, `検索機能`, `取引先担当者`) |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.2.2 |  └ 助詞を含む(`商品の価格`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-3.2.3 |  └ 辞書語と辞書にない日本語の混在(`顧客最終更新日時`) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  | ◯ |
| IN | IN-3.2.4 |  └ ひらがなのみの辞書にない語(`てがみ`, `にもつ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2.5 |  └ 同じ辞書にない語が2回現れる(`検索・顧客・検索`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.2.6 |  └ 読みを推定できない漢字(`𠮷顧客`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.3 | └ **[空白・記号]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3.1 |  └ 括弧・中黒(`単価(円)`, `データ・ベース`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-3.3.2 |  └ ピリオド・スラッシュで区切った英字(`user.id`, `TCP/IP`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3.3 |  └ 空白・ハイフンで区切った辞書語(`顧客 注文-ID`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3.4 |  └ 区切り文字のみ(`（）・`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ **[ASCII以外の英字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4.1 |  └ アクセント付きラテン文字(`café`, `Zürich駅`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4.2 |  └ ギリシャ文字(`α係数`, `ΔT`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.4.3 |  └ キリル文字(`Москва支店`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4.4 |  └ 辞書にない英字(全角`ＸＹ`、半角`XY`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |
| IN | IN-3.5 | └ **[空文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5.1 |  └ 空文字列(`""`、`convertLines`では要素の1つとして) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.6 | └ **[ランダム生成(jqwik)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6.1 |  └ 日本語のみ1〜8文字(ひらがな・カタカナ・小書き・半角カナ・濁点・長音・中黒・漢字・拡張漢字`𠮷`・互換漢字`﨑`・`々〆〇`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6.2 |  └ 日本語/英数字(全角・半角・ラテン拡張・ギリシャ・キリル・ハングル・合字)/空白・記号を1〜6個連結 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[ケーススタイル]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `LOWER_CAMEL_CASE` | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ `UPPER_CAMEL_CASE` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ `SNAKE_CASE` |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.4 | └ `SCREAMING_SNAKE_CASE` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ `KEBAB_CASE` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.6 | └ `SCREAMING_KEBAB_CASE` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[区切り文字(delimiter)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ `,` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ タブ(`\t`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[`convert`の戻り値(物理名)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ **[辞書語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1.1 |  └ 英訳を指定ケースで連結(`customerName`/`CustomerName`/`customer_name`/`CUSTOMER_NAME`/`customer-name`/`CUSTOMER-NAME`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1.2 |  └ 複数語の英訳が単語ごとに分かれる(`orderDateTime`) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1.3 |  └ 同じ見出し語は先に指定したソースの英訳が採られる(`customerTitle`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1.4 |  └ 全角表記でも半角の辞書語にヒットする(`customerId`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1.5 |  └ 辞書語に挟まれた助詞は除去され区切りになる(`product_price`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ **[辞書にない日本語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.1 |  └ ローマ字にフォールバック(`kensaku`) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.2 |  └ 形態素単位で単語に分かれる(`kensakuKinou`, `torihikisaki_tantousha`) |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.3 |  └ 助詞が除去され区切りになる(`shouhin_kakaku`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.4 |  └ 辞書の英訳とローマ字が混在(`customerSaishuuKoushinDateTime`) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.5 |  └ ローマ字の単語にもcamelCase以外のケーススタイルが適用される(`KENSAKU-KINOU`, `KensakuKinou`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.6 |  └ ひらがなのみの語は形態素で分けず表記どおり1語になる(`tegami`, `nimotsu`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ **[空白・記号]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3.1 |  └ 空白・記号は出力から除去され単語境界になる(`tanka_en`, `deeta_beesu`, `user_id`, `tcp_ip`, `customerOrderId`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ **[ASCII以外の英字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4.1 |  └ ASCIIに翻字(`cafe`, `zurich_eki`, `moskva_shiten`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4.2 |  └ ギリシャ文字は名前の単語に置換(`alpha_keisuu`, `deltaT`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4.3 |  └ 翻字・置換した単語にもcamelCase以外のケーススタイルが適用される(`ALPHA_KEISUU`, `zurich-eki`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ **[空の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5.1 |  └ 空文字列を返す(区切り文字のみ/空入力) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ **[不変条件(プロパティ)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6.1 |  └ `[a-z0-9]*(_[a-z0-9]+)*`に一致(記号・非ASCIIを含まない) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6.2 |  └ `[a-z]*(_[a-z]+)*`に一致(英小文字のみ) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[`convertLine`/`convertLines`の戻り値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `論理名+区切り文字+物理名`の1行(`顧客名,customerName`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 空の論理名は区切り文字のみの行(`\t`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 入力と同じ順序・同じ要素数の行の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 終端操作の前は入力の要素が1つも取り出されず(遅延評価)、終端操作の後は全要素(2件)が取り出される |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[辞書リロード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ リロード前は旧辞書(空)で変換される(`kensaku`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ リロード後は追加したエントリが反映される(`search`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[`convertWithDetails`の戻り値(`ConversionResult`)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ `output`は`convert`と同じ規則の物理名(`customer_kensaku_xy_date_time`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.2 | └ `parts`に各部分の表記・単語列・由来が出現順に入る(顧客=`DICTIONARY`、検索=`ROMAJI`、ＸＹ=`ALPHANUMERIC`、日時=`DICTIONARY`で2語) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.3 | └ 助詞・記号は`parts`に含まれない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.4 | └ 空入力は`output`が空文字列、`parts`が空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5 | **[`unregisteredTerms`の戻り値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ すべて辞書にある場合は空リスト |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-5.2 | └ 辞書にない日本語が、助詞を除いた語の単位で出現順に入る(`[検索, 機能]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-5.3 | └ 同じ語は1度だけ入る(`[検索]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5.4 | └ 辞書にない英数字は含まない(`[係数]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5.5 | └ 読みを推定できず物理名に現れない語も含む(`[𠮷]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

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
- C31: `PhysicalNameConverterTest#earlierDictionarySourceWinsForTheSameTerm` — 複数ソースで同じ見出し語は先のソースが優先(`customerTitle`)
- C32: `PhysicalNameConverterTest#fullWidthInputMatchesHalfWidthDictionaryTerm` — `顧客ＩＤ`→`customerId`
- C33: `PhysicalNameConverterTest#appliesNonCamelCaseStylesToRomajiAndTransliteratedWords`（`検索機能`, SCREAMING_KEBAB_CASE）— →`KENSAKU-KINOU`
- C34: `PhysicalNameConverterTest#appliesNonCamelCaseStylesToRomajiAndTransliteratedWords`（`検索機能`, UPPER_CAMEL_CASE）— →`KensakuKinou`
- C35: `PhysicalNameConverterTest#appliesNonCamelCaseStylesToRomajiAndTransliteratedWords`（`α係数`, SCREAMING_SNAKE_CASE）— →`ALPHA_KEISUU`
- C36: `PhysicalNameConverterTest#appliesNonCamelCaseStylesToRomajiAndTransliteratedWords`（`Zürich駅`, KEBAB_CASE）— →`zurich-eki`
- C37: `PhysicalNameConverterTest#convertLinesIsLazy` — 終端操作まで変換されない(遅延評価、連続シナリオのため1列)
- C38: `PhysicalNameConverterTest#keepsHiraganaOnlyWordsIntact`（`てがみ`）— →`tegami`
- C39: `PhysicalNameConverterTest#keepsHiraganaOnlyWordsIntact`（`にもつ`）— →`nimotsu`
- C40: `PhysicalNameConverterTest#dropsParticleBetweenDictionaryWords` — 辞書(商品→product, 価格→price)で`商品の価格`→`product_price`
- C41: `PhysicalNameConverterTest#convertWithDetailsReportsOriginOfEachPart` — `顧客の検索(ＸＹ)日時`→`customer_kensaku_xy_date_time`とその内訳4件
- C42: `PhysicalNameConverterTest#convertWithDetailsOfEmptyInputHasNoParts` — 空入力→物理名は空文字列、内訳は空
- C43: `PhysicalNameConverterTest#unregisteredTermsAreJapaneseWordsMissingFromDictionary`（`顧客名`）— すべて辞書にある→`[]`
- C44: `PhysicalNameConverterTest#unregisteredTermsAreJapaneseWordsMissingFromDictionary`（`顧客の検索機能`）— →`[検索, 機能]`
- C45: `PhysicalNameConverterTest#unregisteredTermsAreJapaneseWordsMissingFromDictionary`（`検索・顧客・検索`）— →`[検索]`(重複なし)
- C46: `PhysicalNameConverterTest#unregisteredTermsAreJapaneseWordsMissingFromDictionary`（`α係数XY`）— →`[係数]`(英数字は含まない)
- C47: `PhysicalNameConverterTest#unregisteredTermsAreJapaneseWordsMissingFromDictionary`（`𠮷顧客`）— →`[𠮷]`(読めない語も含む)

## 3. 変換メモ・抜け漏れ/要確認事項
- 列分割: `convertsDictionaryMatchedWordsToAllSixCaseStyles`はケーススタイルごと(C01〜C06)、`splitsUnknownJapaneseIntoWordsByMorpheme`・`treatsSpacesAndSymbolsAsWordBoundaries`・`convertsNonAsciiLettersToAsciiWords`は入力値の`assertEquals`ごとに列を分割した。`reloadPicksUpChangesFromDictionarySource`(C28)はリロード前の結果確認→ソース差し替え→`reload()`→再変換という後続ステップが前ステップに依存するシナリオのため1列にまとめた。`convertLinesKeepsOrderAndCount`(C26)は1回の`assertEquals`でリスト全体を検証しているため1列とした。
- C29・C30はjqwikのプロパティベーステスト(入力はランダム生成、既定1000回試行)。INはジェネレータの入力ドメイン、OUは不変条件(正規表現への一致)のみで、個々の変換結果の妥当性(読み・訳の正しさ)は確認していない。
- 今回追加したテストで解消: UPPER_CAMEL/SCREAMING_SNAKE/KEBAB/SCREAMING_KEBABとローマ字・翻字語との組み合わせ(C33〜C36)。数字を含む単語との組み合わせは本クラスでは未網羅(ケース整形自体は`CaseFormatterTest`で確認)。
- 修正済み(今回のテストで検証): ひらがなのみの語が助詞除去で壊れる不具合(従来の要確認事項。例: `てがみ`→`mi`、`にもつ`→`motsu`、`ほんや`→`hon`)。`RomajiConverter`でひらがなのみの文字列を表記どおり1語とするよう修正し、本クラス経由でも`tegami`・`nimotsu`になることを確認した(C38・C39)。あわせて、辞書語に挟まれた助詞(ひらがなのみの部分が助詞だけ)は従来どおり除去されることを確認した(C40)。
- 残る制約(仕様として記録、今回は修正しない): ひらがなのみの句に含まれる助詞では分割しない(`しょうひんのかかく`→`shouhinnokakaku`。`RomajiConverterTest`で固定)。辞書語の直後に続くひらがなの並びは先頭の助詞を含めて1語になる(サンプル辞書で`顧客のてがみ`→`customer_notegami`。テストなし)。
- 数字で始まる物理名(例: `3月`→`3Tsuki`)や予約語(例: `class`)がそのまま出力される点 → 解消(仕様として許容。利用者の決定による): 生成した物理名はそのまま返し、識別子としての妥当性の調整は利用側で行う仕様とし、`PhysicalNameConverter#convert`のJavadocとcore/README.mdに明記された。C29の不変条件`[a-z0-9]*(...)`が先頭の数字を許容していることはこの仕様と整合する。
- 意図的にテストしない: `reload()`のアトミック性(並行する`convert`が差し替え前後いずれかの完全な辞書を参照する)・スレッドセーフ性(Javadocに記載)。`AtomicReference`による参照差し替えで担保しており、並行実行の単体テストは再現が不安定になるため。
- 今回追加したテストで解消: `convertLines`の遅延評価(Javadocに記載、C37)。
- 今回追加したテストで解消: 複数の`DictionarySource`を渡した場合の優先順位(C31)、全角/半角の表記揺れで辞書にヒットするケース(C32)。
- 意図的にテストしない: Kuromoji/ICU4Jの初期化失敗時に`PhysicalNameConversionException`が伝播する経路(クラス初期化の失敗を再現するにはクラスローダ操作が必要で、テストの複雑さに見合わないため)。
- 意図的にテストしない: 数字で始まる物理名・予約語の出力は、上記のとおり仕様として「そのまま返す」ことにしたため、個別の出力値を固定する例示テストは追加しない(先頭数字の許容はC29の不変条件の範囲で確認される)。(ひらがなのみの語の破損は修正済み(今回のテストで検証、C38・C39)。)
- `appliesNonCamelCaseStylesToRomajiAndTransliteratedWords`は入力・スタイルの組ごとの`assertEquals`を1列ずつ(C33〜C36)に分割した。`convertLinesIsLazy`は「`convertLines`呼び出し→カウンタ確認→終端操作→カウンタ確認」の後段が前段に依存する連続シナリオのため1列(C37)とした。
- DIFF_SYNC(差分反映): 既存列C01〜C30は番号を維持し、追加4メソッドをC31〜C37として追加した。行はIN-1.4・IN-2.5・IN-3.1.3・OU-1.1.3・OU-1.1.4・OU-1.2.5・OU-1.4.3・OU-2.4を追加した。
- DIFF_SYNC(差分反映)(2回目): 既存列C01〜C37は番号を維持し、追加2メソッドをC38〜C40として追加した(`keepsHiraganaOnlyWordsIntact`は入力ごとの`assertEquals`をC38・C39に分割、`dropsParticleBetweenDictionaryWords`をC40)。行はIN-1.5・IN-3.1.4・IN-3.2.4・OU-1.1.5・OU-1.2.6を追加した。
- DIFF_SYNC(差分反映)(3回目): 列・行の追加なし(テストの変更なし)。`PhysicalNameConverter#convert`のJavadocとcore/README.mdへの追記を反映し、要確認事項(数字で始まる物理名・予約語)を仕様として許容した旨に更新した(「既知の不具合」の扱いを取り下げ)。
- DIFF_SYNC(差分反映)(4回目): 既存列C01〜C40は番号を維持し、変換結果の内訳(`convertWithDetails`・`ConversionResult`)の追加に伴う3メソッドをC41〜C47として追加した(`unregisteredTermsAreJapaneseWordsMissingFromDictionary`は入力ごとの`assertEquals`を1列ずつに分割)。`convert`は`convertWithDetails`の`output`を返す実装に変わったが、結果は変わらない(既存列C01〜C40で確認)。行はIN-2.6・IN-2.7・IN-3.2.5・IN-3.2.6・IN-3.4.4・OU-4・OU-5を追加した。
