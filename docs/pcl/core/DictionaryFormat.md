# PCL: DictionaryFormat

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/dictionary/DictionaryFormat.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/dictionary/DictionaryFormatTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C15)、DIFF_SYNC(C16〜C22を追加)、DIFF_SYNC(C23〜C30を追加)、DIFF_SYNC(要確認事項の解消。列の追加なし)
- 概要: 辞書ファイルの形式(PROPERTIES/CSV/TSV)を表すenum。拡張子からの形式判定(`fromPath`)と、1行1エントリの行形式の解析(`parse`)を担う。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象形式(parse)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `PROPERTIES` | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |
| IN | IN-1.2 | └ `CSV` |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ `TSV` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[parseする行の内容]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ **[コメント・空行]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.1 |  └ `#`で始まる行 | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.2 |  └ `!`で始まる行(`! another comment line` / `!注意…`) | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.3 |  └ 空行 | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.4 |  └ 行頭に空白のあるコメント行(CSV`  # comment` / PROPERTIES`  ! comment`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-2.2 | └ **[区切り文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.1 |  └ `=`で区切られた行(`顧客=customer`) | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |
| IN | IN-2.2.2 |  └ `:`で区切られた行(`名:name`) | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.3 |  └ `,`で区切られた行(`顧客名,customer name`) |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2.4 |  └ TABで区切られた行(`顧客名\tcustomer name`) |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2.5 |  └ 英語表記側に同種/別種の区切り文字を含む(`時刻=time:of=day` / `比率:ratio=a:b`) |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ **[値の内容]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.1 |  └ 英語表記に空白を含む(`customer name`) |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.3.2 |  └ 有効行が複数行ある | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.3 |  └ 見出し語・英語表記の前後に空白を含む(CSV`  顧客 ,  customer name  ` / PROPERTIES`  顧客 =  customer name  ` / TSV`  顧客 <TAB>  customer name  `) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ **[読み飛ばし対象の不正行(有効行`顧客,customer` / `顧客=customer` / `顧客<TAB>customer`と混在)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.1 |  └ 区切り文字を含まない行(`区切りなし`) |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.2 |  └ 見出し語が空の行(CSV`,english only` / PROPERTIES`=english only` / TSV`<TAB>english only`) |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.3 |  └ 英語表記が空の行(CSV`日本語のみ,` / PROPERTIES`日本語のみ=` / TSV`日本語のみ<TAB>`) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[fromPathに渡すパス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `dict.properties` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ `dict.csv` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ `dict.tsv` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 拡張子が大文字(`DICT.CSV`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ ディレクトリを含むパス(`dir/dict.tsv`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ サポート対象外の拡張子(`dict.txt`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ ファイル名を持たないパス(ルート`/`、`getFileName()`が`null`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4 | **[displayName()の対象形式]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `PROPERTIES` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.2 | └ `CSV` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.3 | └ `TSV` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[parseの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 有効行が`DictionaryEntry`としてファイル記載順に返る | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ コメント行・空行は結果に含まれない | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 最初に現れた区切り文字で分割され、以降の区切り文字は英語表記に残る(`time:of=day` / `ratio=a:b`) |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 英語表記内の空白が保持される(`customer name`) |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 不正行は読み飛ばされ、有効行`(顧客, customer)`のみが返る |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ CSVでは`!`始まりの行がエントリとして読み込まれる(`(!注意, caution)`) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ PROPERTIESでは`!`始まりの行がコメント扱いとなり空リストが返る |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 見出し語・英語表記の前後の空白が除去され、英語表記内部の空白は保持される(`(顧客, customer name)`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[fromPathの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `Optional.of(PROPERTIES)` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ `Optional.of(CSV)` |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ `Optional.of(TSV)` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ `Optional.empty()` |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[displayName()の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `プロパティ形式` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ `CSV形式` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ `TSV形式` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `DictionaryFormatTest#propertiesLoadsEntriesInFileOrderIgnoringCommentsAndBlankLines` — PROPERTIES形式で`#`/`!`コメント・空行を読み飛ばし、`=`/`:`区切りの行を記載順に読み込む
- C02: `DictionaryFormatTest#propertiesSplitsAtTheFirstSeparatorOfEitherKind` — PROPERTIES形式で`=`/`:`のうち最初の区切り文字で分割する
- C03: `DictionaryFormatTest#csvLoadsEntriesInFileOrderIgnoringCommentsAndBlankLines` — CSV形式でコメント・空行を読み飛ばし記載順に読み込む
- C04: `DictionaryFormatTest#tsvLoadsEntriesInFileOrderIgnoringCommentsAndBlankLines` — TSV形式でコメント・空行を読み飛ばし記載順に読み込む
- C05: `DictionaryFormatTest#skipsLinesWithoutSeparatorOrWithEmptyTerms`（行`区切りなし`） — 区切り文字のない行を読み飛ばす
- C06: `DictionaryFormatTest#skipsLinesWithoutSeparatorOrWithEmptyTerms`（行`,english only`） — 見出し語が空の行を読み飛ばす
- C07: `DictionaryFormatTest#skipsLinesWithoutSeparatorOrWithEmptyTerms`（行`日本語のみ,`） — 英語表記が空の行を読み飛ばす
- C08: `DictionaryFormatTest#commentCharacterIsSpecificToTheFormat`（1つ目のassert: CSV） — CSVでは`!`はコメント記号でない
- C09: `DictionaryFormatTest#commentCharacterIsSpecificToTheFormat`（2つ目のassert: PROPERTIES） — PROPERTIESでは`!`はコメント記号
- C10: `DictionaryFormatTest#resolvesFormatFromFileExtension`（`dict.properties, PROPERTIES`） — 拡張子`.properties`の判定
- C11: `DictionaryFormatTest#resolvesFormatFromFileExtension`（`dict.csv, CSV`） — 拡張子`.csv`の判定
- C12: `DictionaryFormatTest#resolvesFormatFromFileExtension`（`dict.tsv, TSV`） — 拡張子`.tsv`の判定
- C13: `DictionaryFormatTest#resolvesFormatFromFileExtension`（`DICT.CSV, CSV`） — 拡張子の大文字小文字を区別しない
- C14: `DictionaryFormatTest#resolvesFormatFromFileExtension`（`dir/dict.tsv, TSV`） — ディレクトリ付きパスでもファイル名の拡張子で判定
- C15: `DictionaryFormatTest#returnsEmptyForUnsupportedExtension` — 非対応拡張子は空
- C16: `DictionaryFormatTest#propertiesSkipsLinesWithoutSeparatorOrWithEmptyTerms`（行`区切りなし`） — PROPERTIES形式で区切り文字のない行を読み飛ばす
- C17: `DictionaryFormatTest#propertiesSkipsLinesWithoutSeparatorOrWithEmptyTerms`（行`=english only`） — PROPERTIES形式で見出し語が空の行を読み飛ばす
- C18: `DictionaryFormatTest#propertiesSkipsLinesWithoutSeparatorOrWithEmptyTerms`（行`日本語のみ=`） — PROPERTIES形式で英語表記が空の行を読み飛ばす
- C19: `DictionaryFormatTest#tsvSkipsLinesWithoutSeparatorOrWithEmptyTerms`（行`区切りなし`） — TSV形式で区切り文字のない行を読み飛ばす
- C20: `DictionaryFormatTest#tsvSkipsLinesWithoutSeparatorOrWithEmptyTerms`（行`<TAB>english only`） — TSV形式で見出し語が空の行を読み飛ばす
- C21: `DictionaryFormatTest#tsvSkipsLinesWithoutSeparatorOrWithEmptyTerms`（行`日本語のみ<TAB>`） — TSV形式で英語表記が空の行を読み飛ばす
- C22: `DictionaryFormatTest#stripsWhitespaceAroundTerms` — CSV形式で見出し語・英語表記の前後の空白を除去する
- C23: `DictionaryFormatTest#propertiesStripsWhitespaceAroundTerms` — PROPERTIES形式で見出し語・英語表記の前後の空白を除去する
- C24: `DictionaryFormatTest#tsvStripsWhitespaceAroundTerms` — TSV形式で見出し語・英語表記の前後の空白を除去する
- C25: `DictionaryFormatTest#skipsCommentLineWithLeadingSpaces`（CSV`  # comment`） — 行頭に空白のある`#`コメント行を読み飛ばす
- C26: `DictionaryFormatTest#skipsCommentLineWithLeadingSpaces`（PROPERTIES`  ! comment`） — 行頭に空白のある`!`コメント行を読み飛ばす
- C27: `DictionaryFormatTest#returnsEmptyForPathWithoutFileName` — ファイル名を持たないパス(`/`)は空
- C28: `DictionaryFormatTest#displayNameDescribesTheFormat`（`PROPERTIES, プロパティ形式`） — PROPERTIESの表示名
- C29: `DictionaryFormatTest#displayNameDescribesTheFormat`（`CSV, CSV形式`） — CSVの表示名
- C30: `DictionaryFormatTest#displayNameDescribesTheFormat`（`TSV, TSV形式`） — TSVの表示名

## 3. 変換メモ・抜け漏れ/要確認事項
- `@CsvSource`の各行(C10〜C14)を1列ずつに分割した。`commentCharacterIsSpecificToTheFormat`は形式の異なる2つのassertを独立ケースとして2列(C08/C09)に分割した。
- `skipsLinesWithoutSeparatorOrWithEmptyTerms`は1つのassertで検証しているが、不正行の3パターンが独立した入力条件であるため3列(C05〜C07)に分割した(いずれも有効行`顧客,customer`との混在で、OUは共通)。追加した`propertiesSkipsLinesWithoutSeparatorOrWithEmptyTerms`(C16〜C18)・`tsvSkipsLinesWithoutSeparatorOrWithEmptyTerms`(C19〜C21)も同じ考え方で3列ずつに分割した。
- TSVの見出し語空/英語表記空の行(C20・C21)は、テストのコメントのとおり行の前後の空白(タブを含む)を除去してから区切り文字を探すため、実際には「区切りなし」の行として読み飛ばされる。IN上は見出し語空/英語表記空の入力パターンとして記載した。
- 今回追加したテストで解消: 不正行の読み飛ばしのPROPERTIES/TSVでの検証(C16〜C21)、見出し語・英語表記の前後空白の除去(C22)。
- 今回追加したテストで解消: 前後空白の除去のPROPERTIES/TSVでの検証(C23・C24)、行頭に空白のあるコメント行の読み飛ばし(C25・C26)。
- 今回追加したテストで解消: `fromPath`でファイル名が取得できないパス(ルート`/`)→`Optional.empty()`の分岐(C27)、`displayName()`の値(C28〜C30)。
- 未網羅: Javadocで対象外と明記されたCSVのクォート・プロパティの行継続・エスケープについて、「解釈しない」ことを確認するテストはない(仕様上の対象外のため必須ではない)。
- 区切り文字は行内で最初に現れたものが採用されるため、見出し語側に区切り文字(PROPERTIESの`:`/`=`、CSVの`,`)を含むエントリは表現できない点 → 解消(仕様として許容): `DictionaryFormat`のJavadocとcore/README.mdに、見出し語にその形式の区切り文字(PROPERTIESの`=`・`:`、CSVの`,`、TSVのタブ)を含めることはできず、含める必要がある場合はその文字を区切り文字としない形式を選ぶ(例: `,`を含む見出し語はTSV形式で記述する)こと、2つ目以降の区切り文字は英語表記の一部となることが明記された。
- DIFF_SYNC(差分反映): 既存列C01〜C15は番号を維持し、追加3メソッドをC16〜C22として追加した。行はIN-2.3.3・OU-1.8を追加し、IN-2.4・IN-2.4.2・IN-2.4.3の文言を3形式に対応させた。
- DIFF_SYNC(差分反映)(2回目): 既存列C01〜C22は番号を維持し、追加5メソッドをC23〜C30として追加した(`skipsCommentLineWithLeadingSpaces`は形式の異なる2つのassertを2列、`displayNameDescribesTheFormat`は`@CsvSource`の各行を1列に分割)。行はIN-2.1.4・IN-3.7・IN-4(IN-4.1〜IN-4.3)・OU-3(OU-3.1〜OU-3.3)を追加し、IN-2.3.3の文言を3形式に対応させた。
- DIFF_SYNC(差分反映)(3回目): 列・行の追加なし(テストの変更なし)。`DictionaryFormat`のJavadocとcore/README.mdへの追記を反映し、要確認事項(見出し語に区切り文字を含むエントリ)を解消として記載した。
