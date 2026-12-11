# PCL: WordSegmenter

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/segment/WordSegmenter.java`(+ `core/src/main/java/cherry/pnamegen/core/segment/Segment.java`)
- テストクラス: `core/src/test/java/cherry/pnamegen/core/segment/WordSegmenterTest.java`, `core/src/test/java/cherry/pnamegen/core/segment/WordSegmenterPropertyTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C18)、DIFF_SYNC(C19〜C27を追加)、DIFF_SYNC(C17の対応先を置き換え、C28を追加)
- 概要: 入力文字列を辞書との最長一致を優先して`Segment`列(`Matched`/`Japanese`/`Other`)に分割する。辞書にない文字は同じ文字種(日本語/英数字)の連続をまとめ、辞書にない空白・記号は区切りとして除去する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[辞書の内容]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `顧客`→customer, `名`→name | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `顧客`→customer のみ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.3 | └ 記号を含む見出し語 `C++`→cpp のみ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ `顧客`, `名`, `ID`(固定辞書) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.5 | └ `顧客`→customer, `顧客名`→customer name |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ `ID`→ID のみ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2 | **[入力文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ **[辞書にヒットする部分]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.1 |  └ 辞書語の連続(`顧客名`) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.2 |  └ 辞書語の後に辞書にない文字が続く(`顧客 名`, `顧客ABC`, `顧客ABC検索123`) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.3 |  └ 記号を含む見出し語に一致し、後に日本語が続く(`C++言語`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.4 |  └ 辞書にない文字の連続の後に辞書語が続く(`検索顧客`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.5 |  └ 短い辞書語と長い辞書語の両方に一致し得る(`顧客名`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.1.6 |  └ 全角表記で半角の辞書語に一致する(`ＩＤ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ **[辞書にない文字の連続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.1 |  └ 漢字の連続(`検索機能`) |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.2 |  └ 英大文字・数字の連続(`ABC123`) |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.3 |  └ 踊り字`々`を含む(`佐々木`) |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.4 |  └ サロゲートペアの漢字`𠮷`を含む(`𠮷野家`, `AB𠮷`) |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.5 |  └ 半角カタカナ(`ｶﾅﾒｲ`) |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.6 |  └ 全角英数字(`ＡＢＣ１２３`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2.7 |  └ アクセント付きラテン文字(`café`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2.8 |  └ ギリシャ文字(`αβ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2.9 |  └ 長音記号`ー`を含むカタカナ(`ユーザー`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.2.10 |  └ `〆`を含む(`〆切日`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ **[文字種の境界]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.1 |  └ 英数字→日本語(`AB𠮷`) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.2 |  └ 辞書語→英数字(`顧客ABC`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.3 |  └ 辞書語・英字・漢字・数字が交互(`顧客ABC検索123`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ **[区切り文字(辞書にない空白・記号)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.1 |  └ 半角空白(`顧客 名`) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.2 |  └ 全角括弧(`単価（円）`) |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.3 |  └ 中黒(`データ・ベース`) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.4 |  └ ピリオド(`user.id`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.5 |  └ 末尾の連続記号(`C++`、辞書に`C++`なし) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.6 |  └ 区切り文字のみ(` ・()/ `) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ **[ランダム生成(jqwik)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5.1 |  └ 日本語(`顧客名検索機能さとうカタカナー々𠮷`)の0〜4文字、英数字(`ABCIDxyz019ＡＩＤ１éαΔ`。全角・アクセント付き・ギリシャ文字を含む)の0〜4文字、区切り文字(半角/全角空白・`-_./()（）・、!+#`)の0〜2文字を1〜6個連結(空文字列も生成され得る) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.6 | └ **[空文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6.1 |  └ `""` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[生成されるSegmentの種別]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `Matched`(元の表記, ヒットした辞書エントリ) | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `Japanese`(元の表記) |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.3 | └ `Other`(元の表記) |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-2 | **[分割位置・内容]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 辞書語ごとに分割される(`顧客` + `名`、要素数2) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 辞書にない同じ文字種の連続は1つのSegmentにまとまる(`検索機能`, `ABC123`, `佐々木`, `𠮷野家`, `ｶﾅﾒｲ`) |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-2.3 | └ 文字種が変わる位置で分割される(`AB` + `𠮷`, `顧客` + `ABC`) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ サロゲートペアが分断されない |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 区切り文字の位置で分割され、区切り文字はどのSegmentにも含まれない(`単価` + `円`, `データ` + `ベース`, `user` + `id`, `C`) |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 区切り文字のみの入力は空リスト |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ 記号を含む辞書語は区切り文字より優先して1つの`Matched`になる(`C++` + `言語`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ 辞書にない文字の連続は、辞書語が始まる位置で打ち切られる(`Japanese(検索)` + `Matched(顧客)`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ 最長一致の辞書語が採られる(`Matched(顧客名)`の1要素) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ `Matched.text`は入力の元の表記(`ＩＤ`)のまま、エントリは辞書の`ID` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.11 | └ 空文字列の入力は空リスト |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[不変条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 全Segmentの`text`を連結すると、入力から区切り文字を除いたものに一致する(区切り文字以外の文字は失われず、順序も変わらない) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ `text`が空のSegmentは生成されない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 辞書にない日本語の`Japanese`Segmentは日本語の文字のみからなる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.4 | └ 辞書にない`Other`Segmentは日本語以外かつ区切り文字以外の文字のみからなる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.5 | └ `Matched`Segmentの`text`の長さはヒットした辞書エントリの見出し語の長さに等しい |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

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
- C17: `WordSegmenterPropertyTest#concatenationOfSegmentTextsEqualsInputWithoutSeparators`（jqwik @Property）— text連結が入力から区切り文字を除いたものに一致
- C18: `WordSegmenterPropertyTest#noSegmentHasEmptyText`（jqwik @Property）— 空textのSegmentなし
- C19: `WordSegmenterTest#dictionaryWordStartingInsideAnUnmatchedRunCutsTheRun` — `検索顧客` + `Japanese(検索)`,`Matched(顧客)`
- C20: `WordSegmenterTest#prefersTheLongestDictionaryMatch` — `顧客名` + `Matched(顧客名)`
- C21: `WordSegmenterTest#matchedSegmentKeepsTheOriginalNotationOfTheInput` — `ＩＤ` + `Matched(ＩＤ, ID→ID)`
- C22: `WordSegmenterTest#groupsNonAsciiAlphanumericsIntoOtherSegment`（`ＡＢＣ１２３`）— 全角英数字を1つの`Other`
- C23: `WordSegmenterTest#groupsNonAsciiAlphanumericsIntoOtherSegment`（`café`）— アクセント付きラテン文字を1つの`Other`
- C24: `WordSegmenterTest#groupsNonAsciiAlphanumericsIntoOtherSegment`（`αβ`）— ギリシャ文字を1つの`Other`
- C25: `WordSegmenterTest#keepsLongVowelMarkAndShimeInsideJapaneseRun`（`ユーザー`）— 長音記号を含めて1つの`Japanese`
- C26: `WordSegmenterTest#keepsLongVowelMarkAndShimeInsideJapaneseRun`（`〆切日`）— `〆`を含めて1つの`Japanese`
- C27: `WordSegmenterTest#emptyInputProducesNoSegments` — `""`→空リスト
- C28: `WordSegmenterPropertyTest#unmatchedSegmentsConsistOfASingleCharacterClass`（jqwik @Property）— `Japanese`は日本語のみ、`Other`は日本語・区切り文字以外のみ、`Matched.text`の長さ=見出し語の長さ

## 3. 変換メモ・抜け漏れ/要確認事項
- 列分割: `keepsIterationMarkAndSurrogatePairKanjiInsideJapaneseRun`(C04〜C06)と`dropsSpacesAndSymbolsAndSplitsWordsThere`(C08〜C12)は入力値ごとの`assertEquals`が独立しているため列を分割した。
- C17・C18・C28はjqwikのプロパティベーステスト(入力はランダム生成、既定1000回試行)。ジェネレータは日本語(`ー`・`々`・`𠮷`を含む)・英数字(全角・アクセント付き・ギリシャ文字を含む)・区切り文字(空白・記号・中黒)を混在させ、空文字列も生成し得る(テスト内での空文字列の早期returnは削除された)。
- 修正済み(検証の弱いテスト): 従来のC17(`concatenationOfSegmentTextsEqualsOriginalInput`)は、ジェネレータが区切り文字を含まない入力のみを生成していたため「区切り文字を含まない入力」に限った不変条件しか確認していなかった。`concatenationOfSegmentTextsEqualsInputWithoutSeparators`に置き換え、区切り文字を含む任意の入力で、連結結果が入力から区切り文字を除いたものに一致する(区切り文字以外の文字が失われず順序も保たれる)ことを確認するようにした。あわせてC28で、辞書にない部分の文字種の一貫性と`Matched.text`の長さを確認する。WordSegmenterを意図的に壊す(辞書にない文字の連続の末尾1文字を落とす)と新しいプロパティが失敗し、この種の欠陥を検出できることを確認済み。
- `Segment`(sealed interface)は本テストでレコードの等価性(`assertEquals`)を通じて間接的に確認しているのみで、専用のテストはない。
- 今回追加したテストで解消: 辞書にない文字の連続の途中から辞書語が始まる場合に、そこで連続が打ち切られる振る舞い(`continuesRun`の辞書照合、C19)。
- 今回追加したテストで解消: 最長一致の優先(C20)、全角/半角の表記揺れでのヒット時に`Matched.text`が元の表記のまま保持されること(C21)。
- 今回追加したテストで解消: 全角英数字・アクセント付きラテン文字・ギリシャ文字が`Other`にまとまること(C22〜C24)、長音記号`ー`・`〆`が`Japanese`に含まれること(C25・C26)、空文字列入力(→空リスト、C27)。
- DIFF_SYNC(差分反映): 既存列C01〜C18は番号を維持し、追加6メソッドをC19〜C27として追加した(入力ごとの`assertEquals`を1列ずつに分割)。行はIN-1.5・IN-1.6・IN-2.1.4〜IN-2.1.6・IN-2.2.6〜IN-2.2.10・IN-2.6(IN-2.6.1)・OU-2.8〜OU-2.11を追加した。

- DIFF_SYNC(差分反映)(2回目): `concatenationOfSegmentTextsEqualsOriginalInput`が`concatenationOfSegmentTextsEqualsInputWithoutSeparators`に置き換えられたため、C17の対応先を差し替えた(列番号は維持)。追加メソッド`unmatchedSegmentsConsistOfASingleCharacterClass`をC28として追加した。行はOU-3.3〜OU-3.5を追加し、IN-2.5.1(ジェネレータのドメイン)とOU-3.1の文言を更新した。C18(`noSegmentHasEmptyText`)は空文字列を除外しなくなったが、確認事項に変更はない。