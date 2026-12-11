# PCL: WordSegmenter

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/segment/WordSegmenter.java`(+ `core/src/main/java/cherry/pnamegen/core/segment/Segment.java`)
- テストクラス: `core/src/test/java/cherry/pnamegen/core/segment/WordSegmenterTest.java`, `core/src/test/java/cherry/pnamegen/core/segment/WordSegmenterPropertyTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: 入力文字列を辞書との最長一致を優先して`Segment`列(`Matched`/`Japanese`/`Other`)に分割する。辞書にない文字は同じ文字種(日本語/英数字)の連続をまとめ、辞書にない空白・記号は区切りとして除去する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[辞書の内容]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `顧客`→customer, `名`→name | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `顧客`→customer のみ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ 記号を含む見出し語 `C++`→cpp のみ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ `顧客`, `名`, `ID`(固定辞書) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[入力文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ **[辞書にヒットする部分]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.1 |  └ 辞書語の連続(`顧客名`) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.2 |  └ 辞書語の後に辞書にない文字が続く(`顧客 名`, `顧客ABC`, `顧客ABC検索123`) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.1.3 |  └ 記号を含む見出し語に一致し、後に日本語が続く(`C++言語`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ **[辞書にない文字の連続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.1 |  └ 漢字の連続(`検索機能`) |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.2 |  └ 英大文字・数字の連続(`ABC123`) |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.3 |  └ 踊り字`々`を含む(`佐々木`) |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.4 |  └ サロゲートペアの漢字`𠮷`を含む(`𠮷野家`, `AB𠮷`) |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.5 |  └ 半角カタカナ(`ｶﾅﾒｲ`) |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ **[文字種の境界]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.1 |  └ 英数字→日本語(`AB𠮷`) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.2 |  └ 辞書語→英数字(`顧客ABC`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.3.3 |  └ 辞書語・英字・漢字・数字が交互(`顧客ABC検索123`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ **[区切り文字(辞書にない空白・記号)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.1 |  └ 半角空白(`顧客 名`) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.2 |  └ 全角括弧(`単価（円）`) |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.3 |  └ 中黒(`データ・ベース`) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4.4 |  └ ピリオド(`user.id`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4.5 |  └ 末尾の連続記号(`C++`、辞書に`C++`なし) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4.6 |  └ 区切り文字のみ(` ・()/ `) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ **[ランダム生成(jqwik)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5.1 |  └ 漢字・ひらがな・カタカナ(`顧客名検索機能さとうカタカナ`)と英大文字A〜Zの0〜4文字を1〜5個連結(区切り文字なし、空文字列は検証対象外) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[生成されるSegmentの種別]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `Matched`(元の表記, ヒットした辞書エントリ) | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ `Japanese`(元の表記) |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ `Other`(元の表記) |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |
| OU | OU-2 | **[分割位置・内容]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 辞書語ごとに分割される(`顧客` + `名`、要素数2) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 辞書にない同じ文字種の連続は1つのSegmentにまとまる(`検索機能`, `ABC123`, `佐々木`, `𠮷野家`, `ｶﾅﾒｲ`) |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 文字種が変わる位置で分割される(`AB` + `𠮷`, `顧客` + `ABC`) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ サロゲートペアが分断されない |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 区切り文字の位置で分割され、区切り文字はどのSegmentにも含まれない(`単価` + `円`, `データ` + `ベース`, `user` + `id`, `C`) |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.6 | └ 区切り文字のみの入力は空リスト |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.7 | └ 記号を含む辞書語は区切り文字より優先して1つの`Matched`になる(`C++` + `言語`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[不変条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 全Segmentの`text`を連結すると元の入力に一致する(区切り文字を含まない入力) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-3.2 | └ `text`が空のSegmentは生成されない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `WordSegmenterTest#splitsIntoDictionaryMatchedSegments` — `顧客名` + `Matched(顧客)`,`Matched(名)`
- C02: `WordSegmenterTest#groupsConsecutiveUnmatchedJapaneseCharactersIntoOneSegment` — `検索機能` + `Japanese(検索機能)`
- C03: `WordSegmenterTest#groupsConsecutiveUnmatchedAlphanumericCharactersIntoOneSegment` — `ABC123` + `Other(ABC123)`
- C04: `WordSegmenterTest#keepsIterationMarkAndSurrogatePairKanjiInsideJapaneseRun`（`佐々木`）— 踊り字を含めて1Segment
- C05: `WordSegmenterTest#keepsIterationMarkAndSurrogatePairKanjiInsideJapaneseRun`（`𠮷野家`）— サロゲートペアを含めて1Segment
- C06: `WordSegmenterTest#keepsIterationMarkAndSurrogatePairKanjiInsideJapaneseRun`（`ｶﾅﾒｲ`）— 半角カタカナを1Segment
- C07: `WordSegmenterTest#neverSplitsASurrogatePair` — `AB𠮷` + `Other(AB)`,`Japanese(𠮷)`
- C08: `WordSegmenterTest#dropsSpacesAndSymbolsAndSplitsWordsThere`（`顧客 名`）— 空白で分割・除去
- C09: `WordSegmenterTest#dropsSpacesAndSymbolsAndSplitsWordsThere`（`単価（円）`）— 全角括弧で分割・除去
- C10: `WordSegmenterTest#dropsSpacesAndSymbolsAndSplitsWordsThere`（`データ・ベース`）— 中黒で分割・除去
- C11: `WordSegmenterTest#dropsSpacesAndSymbolsAndSplitsWordsThere`（`user.id`）— ピリオドで分割・除去
- C12: `WordSegmenterTest#dropsSpacesAndSymbolsAndSplitsWordsThere`（`C++`）— 末尾記号を除去
- C13: `WordSegmenterTest#separatorOnlyInputProducesNoSegments` — ` ・()/ `→空リスト
- C14: `WordSegmenterTest#dictionaryEntryContainingSymbolsTakesPrecedenceOverSeparators` — `C++言語` + `Matched(C++)`,`Japanese(言語)`
- C15: `WordSegmenterTest#splitsAtBoundaryBetweenDifferentCharacterClasses` — `顧客ABC` + `Matched(顧客)`,`Other(ABC)`
- C16: `WordSegmenterTest#concatenationOfSegmentsEqualsOriginalInput` — `顧客ABC検索123`のtext連結が入力に一致
- C17: `WordSegmenterPropertyTest#concatenationOfSegmentTextsEqualsOriginalInput`（jqwik @Property）— text連結が入力に一致
- C18: `WordSegmenterPropertyTest#noSegmentHasEmptyText`（jqwik @Property）— 空textのSegmentなし

## 3. 変換メモ・抜け漏れ/要確認事項
- 列分割: `keepsIterationMarkAndSurrogatePairKanjiInsideJapaneseRun`(C04〜C06)と`dropsSpacesAndSymbolsAndSplitsWordsThere`(C08〜C12)は入力値ごとの`assertEquals`が独立しているため列を分割した。
- C17・C18はjqwikのプロパティベーステスト(入力はランダム生成、既定1000回試行)。ジェネレータは区切り文字を含まない入力のみを生成するため、OU-3.1(連結=入力)は「区切り文字を含まない入力」に限った不変条件である(区切り文字を含む入力では区切り文字が除去されるため成り立たない)。空文字列はテスト内で早期returnしており検証対象外。
- `Segment`(sealed interface)は本テストでレコードの等価性(`assertEquals`)を通じて間接的に確認しているのみで、専用のテストはない。
- 未網羅: 辞書にない文字の連続の途中から辞書語が始まる場合に、そこで連続が打ち切られる振る舞い(`continuesRun`の辞書照合、例: `検索顧客` + `Japanese(検索)`,`Matched(顧客)`)を明示的に検証する例示テストがない(プロパティテストでは連結の一致のみ確認)。
- 未網羅: 最長一致の優先(例: `顧客`と`顧客名`の両方が辞書にある場合に`顧客名`を採る)、全角/半角等の表記揺れでのヒット時に`Matched.text`が元の表記のまま保持されることは本クラスのテストにない(索引側`lookup`のテストで確認されている可能性あり)。
- 未網羅: 全角英数字・アクセント付きラテン文字・ギリシャ文字等が`Other`にまとまること、長音記号`ー`・`〆`等(`Characters`で日本語扱いの記号)が`Japanese`に含まれることを本クラスで確認するテストがない。空文字列入力(→空リスト)の例示テストもない。
