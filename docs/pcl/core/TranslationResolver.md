# PCL: TranslationResolver

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/translate/TranslationResolver.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/translate/TranslationResolverTest.java`, `core/src/test/java/cherry/pnamegen/core/translate/TranslationResolverPropertyTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C05)、DIFF_SYNC(C06〜C08を追加)、DIFF_SYNC(C05の対応先を置き換え)、DIFF_SYNC(C09・C10を追加)
- 概要: `Segment`列を、英単語列とその由来を持つ内訳(`ConversionResult.Part`)の列に変換する。`Matched`は辞書の英訳を空白で分けた語、`Japanese`は`RomajiConverter`によるローマ字の単語列、`Other`は`AsciiTransliterator`によるASCII英数字の単語列を採用する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[`Segment.Matched`(辞書ヒット)]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 英訳が空白区切りの複数語(`date time`, `unit price`) | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-1.2 | └ 英訳が1語(`customer`, `name`, `order`) |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 英訳の前後・語間に余分な空白がある(` date  time `) |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 英訳が大文字(`ID`、Segmentの表記は`ＩＤ`) |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[`Segment.Japanese`(辞書にない日本語)]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 読みを推定できるひらがな(`さとう`, `けんさく`, `とうきょう`) |  | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 読みを推定できない漢字(`𠮷`) |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2.3 | └ 助詞のみ(`の`) |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 複数語になる漢字(`検索機能`) |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 助詞に続けて複数語になる漢字(`の検索機能`) |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[`Segment.Other`(辞書にない英数字)]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 半角英数字(`ID`, `ABC`, `123`, `XY9`) |  |  | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-3.2 | └ 全角英字(`ＩＤ`) |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |
| IN | IN-3.3 | └ アクセント付きラテン文字(`café`) |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.4 | └ 複数語に展開されるギリシャ文字を含む英数字(`ΔT`, `αβ`) |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4 | **[Segment列の構成]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 1要素 | ◯ | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |
| IN | IN-4.2 | └ 2要素(`Japanese(𠮷)`, `Other(ID)`) |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ ランダム生成: 上記4種のSegmentを1〜5個(jqwik) |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.4 | └ 空(0要素) |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.5 | └ 3要素(`Matched`・`Japanese`・`Other`の各1件) |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[戻り値の単語列(全内訳の`words`を連結したもの)]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 英訳を空白で分けた各語になる(`[date, time]`) | ◯ |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 辞書にない日本語はローマ字の単語になる(`[satou]`) |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 読みを推定できない日本語Segmentは単語を生成せず、後続Segmentの単語は残る(`[ID]`) |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 辞書にない英数字はASCII英数字の単語になる(`ID`) |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 全角英数字は半角に正規化される(`ＩＤ`→`ID`) |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.6 | └ 余分な空白による空の単語は含まれない(`[date, time]`) |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ 空リストが返る |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 英訳の大文字小文字がそのまま渡る(`[ID]`) |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[不変条件(プロパティ)]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 空でないSegment列から空でない単語列が得られる(C05の置き換えにより検証対象外。日本語Segmentのみの列では成り立たない) |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 単語数 ≥ Segment数(C05の置き換えにより検証対象外。日本語Segmentは0語となり得るため成り立たない) |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ すべての単語が空でないASCII英数字(`[A-Za-z0-9]+`) |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 単語数 ≥ `Matched`と`Other`のSegment数(日本語Segmentは0語となり得る) |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[戻り値の内訳(`ConversionResult.Part`)]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ Segmentの順序どおりに並び、由来が`DICTIONARY`・`ROMAJI`・`ALPHANUMERIC`になる |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.2 | └ 日本語のSegmentは単語ごとに分かれ、助詞は含まれない(`検索`, `機能`) |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ 辞書・英数字の部分の表記は元のまま(`ＩＤ`) |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.4 | └ 読みを推定できない日本語は、単語が空の`ROMAJI`として残る |  |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `TranslationResolverTest#splitsMultiWordTargetTermIntoSeparateWords` — `Matched(日時→date time)`→`[date, time]`
- C02: `TranslationResolverTest#fallsBackToRomajiForUnmatchedJapaneseSegment` — `Japanese(さとう)`→`[satou]`
- C03: `TranslationResolverTest#dropsJapaneseSegmentWhoseReadingCannotBeEstimated` — `Japanese(𠮷)`,`Other(ID)`→`[ID]`
- C04: `TranslationResolverTest#normalizesFullWidthAlphanumericPassthroughToHalfWidth` — `Other(ＩＤ)`→`[ID]`
- C05: `TranslationResolverPropertyTest#everyWordIsAsciiAndMatchedOrAlphanumericSegmentsAlwaysProduceWords`（jqwik @Property）— 全単語が`[A-Za-z0-9]+`・単語数≥`Matched`+`Other`のSegment数
- C06: `TranslationResolverTest#ignoresExtraSpacesInTargetTerm` — `Matched(日時→ date  time )`→`[date, time]`
- C07: `TranslationResolverTest#emptySegmentListProducesNoWords` — 空のSegment列→`[]`
- C08: `TranslationResolverTest#keepsCaseOfDictionaryTargetTerm` — `Matched(ＩＤ→ID)`→`[ID]`
- C09: `TranslationResolverTest#partsKeepSegmentOrderAndOrigin` — `Matched(日時)`,`Japanese(の検索機能)`,`Other(ＩＤ)`→内訳4件
- C10: `TranslationResolverTest#unreadableJapaneseIsKeptAsPartWithoutWords` — `Japanese(𠮷)`→単語が空の内訳1件

## 3. 変換メモ・抜け漏れ/要確認事項
- 各`@Test`は単一の入力・単一の`assertEquals`のため1テスト=1列とした。C05はjqwikのプロパティベーステスト(入力はランダム生成、既定1000回試行)で、INはジェネレータのドメイン(各種Segmentを1〜5個)、OUは`assert`で確認する不変条件である。
- 修正済み(検証の弱いテスト): 従来のC05(`nonEmptySegmentListProducesNonEmptyWordList`)の不変条件(単語数 ≥ Segment数)は、ジェネレータが読みを推定できる語・助詞を含まない語に限定していたために成り立っていたもので、任意の入力に対する仕様ではなかった。`everyWordIsAsciiAndMatchedOrAlphanumericSegmentsAlwaysProduceWords`に置き換え、ジェネレータに単語を生まない日本語(`の`, `𠮷`)・2語になる日本語(`検索機能`)・複数語に展開される/音訳される英数字(`ΔT`, `αβ`, `ＩＤ`, `café`)を加えたうえで、全単語がASCII英数字であること、単語数 ≥ `Matched`と`Other`のSegment数であることを確認するようにした(OU-2.3・OU-2.4)。OU-2.1・OU-2.2は行を残し、検証対象外とした。TranslationResolverを意図的に壊す(`Other`の単語を落とす)と新しいプロパティが失敗し、この種の欠陥を検出できることを確認済み。
- 今回追加したテストで解消: 英訳の先頭・末尾・連続空白で空の単語が除外される分岐(`!word.isEmpty()`、C06)。
- 今回追加したテストで解消: 空のSegment列(→空リスト、C07)、英訳の大文字小文字がそのまま渡ること(`ID`、C08)。
- 今回追加したテストで解消: 複数Segmentにまたがる単語順の保持(C09)。
- 一部解消: `Other`がギリシャ文字等で複数語に展開されるケース、`Japanese`が形態素で複数語に分かれるケースはC05のジェネレータに含まれるようになった(単語数の下限と単語の形式のみ確認。具体的な展開結果は`AsciiTransliteratorTest`・`RomajiConverterTest`の責務)。
- DIFF_SYNC(差分反映): 既存列C01〜C05は番号を維持し、追加3メソッドをC06〜C08として追加した。行はIN-1.3・IN-1.4・IN-4.4・OU-1.6〜OU-1.8を追加した。

- DIFF_SYNC(差分反映)(2回目): `nonEmptySegmentListProducesNonEmptyWordList`が`everyWordIsAsciiAndMatchedOrAlphanumericSegmentsAlwaysProduceWords`に置き換えられたため、C05の対応先を差し替えた(列番号は維持、列の追加なし)。行はIN-2.3・IN-2.4・IN-3.3・IN-3.4・OU-2.3・OU-2.4を追加し、IN-2.2・IN-3.2にC05の◯を追加した。OU-2.1・OU-2.2は削除せず、C05の◯を外して検証対象外である旨を文言に追記した。
- DIFF_SYNC(差分反映)(3回目): `resolve`の戻り値を単語列(`List<String>`)から内訳(`List<ConversionResult.Part>`)に変更した。既存列C01〜C08は番号を維持し、テストのヘルパー`resolveToWords()`(内訳の単語列を連結)経由の検証とした。追加2メソッドをC09・C10として追加した。行はIN-2.5・IN-4.5・OU-3を追加した。未網羅としていた複数Segmentにまたがる順序の保持は、C09で確認した。
