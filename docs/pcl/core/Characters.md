# PCL: Characters

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/text/Characters.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/text/CharactersTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: 文字種の判定(日本語文字・単語区切り文字、コードポイント単位)と文字表記の変換(全角ASCII→半角、ひらがな→カタカナ)を行うユーティリティ。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 | C35 | C36 | C37 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象メソッド]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `isJapanese(int)` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `isWordSeparator(int)` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `toHalfWidth(char)` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ `toKatakana(String)` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[入力文字の種別]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ **[日本語の用字(HIRAGANA/KATAKANA/HAN)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.1 |  └ ひらがな(`あ`) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.2 |  └ カタカナ(`ア`) |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.3 |  └ 漢字・基本領域(`漢` / `顧客`) |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.1.4 |  └ 踊り字`々` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.5 |  └ 漢数字`〇` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.6 |  └ CJK統合漢字拡張A(`㐂`) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.7 |  └ CJK統合漢字拡張B・サロゲートペア(`𠮷`) |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.8 |  └ CJK互換漢字(`﨑`) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.9 |  └ 半角カタカナ(`ｶ` / `ｱ` / `ｶﾅ`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.1.10 |  └ カタカナ拡張・小書き(`ㇰ`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ **[用字COMMONだが日本語扱いの文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.1 |  └ 長音記号(`ー`) |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.2 |  └ しめ(`〆`) |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.3 |  └ 半角長音記号(`ｰ`) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.4 |  └ 半角濁点・半濁点(`ﾞ` / `ﾟ`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ **[英数字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.1 |  └ 半角英字(`A` / `abc`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.3.2 |  └ 半角数字(`1`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.3 |  └ 全角英字(`Ａ` / `Ｉ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.4 |  └ 全角数字(`１`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ **[空白・記号]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.1 |  └ 半角スペース(`' '`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.2 |  └ 全角スペース(U+3000) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4.3 |  └ ASCII記号(`_` / `(` / `-_./()!+&`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.4 |  └ 全角括弧(`（` / `）`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.5 |  └ 和文約物(`、` / `。` / `・`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.6 |  └ 全角ASCII範囲の下限(`！` U+FF01) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4.7 |  └ 全角ASCII範囲の上限(`～` U+FF5E) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ **[文字列入力(toKatakana)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5.1 |  └ ひらがな・漢字・英字・長音の混在(`さとう顧客ABCー`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.5.2 |  └ `ゔ`・小書き`ぁ`を含むひらがな(`ゔぁ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[isJapaneseの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `true` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `false` |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[isWordSeparatorの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `true`(全文字) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ `false`(全文字) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[toHalfWidthの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 対応する半角ASCII文字に変換される(`I` / `1` / `!` / `~`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 半角スペースに変換される |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ 入力文字がそのまま返る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-4 | **[toKatakanaの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ ひらがなのみカタカナに変換され他はそのまま(`サトウ顧客ABCー`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.2 | └ `ヴァ`に変換される |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `CharactersTest#isJapaneseAcceptsHiraganaKatakanaAndKanji`（`あ`） — ひらがなは日本語
- C02: `CharactersTest#isJapaneseAcceptsHiraganaKatakanaAndKanji`（`ア`） — カタカナは日本語
- C03: `CharactersTest#isJapaneseAcceptsHiraganaKatakanaAndKanji`（`ー`） — 長音記号は日本語
- C04: `CharactersTest#isJapaneseAcceptsHiraganaKatakanaAndKanji`（`漢`） — 漢字は日本語
- C05: `CharactersTest#isJapaneseAcceptsIterationMarksAndKanjiOutsideTheBasicBlock`（`々`） — 踊り字は日本語
- C06: `CharactersTest#isJapaneseAcceptsIterationMarksAndKanjiOutsideTheBasicBlock`（`〆`） — しめは日本語
- C07: `CharactersTest#isJapaneseAcceptsIterationMarksAndKanjiOutsideTheBasicBlock`（`〇`） — 漢数字ゼロは日本語
- C08: `CharactersTest#isJapaneseAcceptsIterationMarksAndKanjiOutsideTheBasicBlock`（`㐂`） — 拡張A漢字は日本語
- C09: `CharactersTest#isJapaneseAcceptsIterationMarksAndKanjiOutsideTheBasicBlock`（`𠮷`） — 拡張B漢字(サロゲートペア)は日本語
- C10: `CharactersTest#isJapaneseAcceptsIterationMarksAndKanjiOutsideTheBasicBlock`（`﨑`） — 互換漢字は日本語
- C11: `CharactersTest#isJapaneseAcceptsHalfWidthKatakanaAndSoundMarks`（`ｶ`） — 半角カタカナは日本語
- C12: `CharactersTest#isJapaneseAcceptsHalfWidthKatakanaAndSoundMarks`（`ｰ`） — 半角長音記号は日本語
- C13: `CharactersTest#isJapaneseAcceptsHalfWidthKatakanaAndSoundMarks`（`ﾞ`, `ﾟ`） — 半角濁点・半濁点は日本語
- C14: `CharactersTest#isJapaneseAcceptsHalfWidthKatakanaAndSoundMarks`（`ㇰ`） — カタカナ拡張は日本語
- C15: `CharactersTest#isJapaneseRejectsAsciiAndFullWidthAlphanumerics`（`A`） — 半角英字は日本語でない
- C16: `CharactersTest#isJapaneseRejectsAsciiAndFullWidthAlphanumerics`（`1`） — 半角数字は日本語でない
- C17: `CharactersTest#isJapaneseRejectsAsciiAndFullWidthAlphanumerics`（`Ａ`） — 全角英字は日本語でない
- C18: `CharactersTest#isJapaneseRejectsAsciiAndFullWidthAlphanumerics`（`_`） — 記号は日本語でない
- C19: `CharactersTest#isJapaneseRejectsAsciiAndFullWidthAlphanumerics`（`' '`） — 空白は日本語でない
- C20: `CharactersTest#isJapaneseRejectsAsciiAndFullWidthAlphanumerics`（`(`） — 括弧は日本語でない
- C21: `CharactersTest#isJapaneseRejectsAsciiAndFullWidthAlphanumerics`（`、`） — 読点は日本語でない
- C22: `CharactersTest#isWordSeparatorAcceptsSpacesSymbolsAndMiddleDot`（半角/全角スペース） — 空白は区切り
- C23: `CharactersTest#isWordSeparatorAcceptsSpacesSymbolsAndMiddleDot`（`-_./()!+&`） — ASCII記号は区切り
- C24: `CharactersTest#isWordSeparatorAcceptsSpacesSymbolsAndMiddleDot`（`（）`） — 全角括弧は区切り
- C25: `CharactersTest#isWordSeparatorAcceptsSpacesSymbolsAndMiddleDot`（`・、。`） — 中黒・和文約物は区切り
- C26: `CharactersTest#isWordSeparatorRejectsJapaneseAndAlphanumerics`（`あアｱ漢々ー`） — 日本語文字は区切りでない
- C27: `CharactersTest#isWordSeparatorRejectsJapaneseAndAlphanumerics`（`A1Ａ１`） — 英数字(半角/全角)は区切りでない
- C28: `CharactersTest#toHalfWidthConvertsFullWidthAsciiAndSpace`（`Ｉ`） — 全角英字→半角
- C29: `CharactersTest#toHalfWidthConvertsFullWidthAsciiAndSpace`（`１`） — 全角数字→半角
- C30: `CharactersTest#toHalfWidthConvertsFullWidthAsciiAndSpace`（`！`） — 変換範囲の下限
- C31: `CharactersTest#toHalfWidthConvertsFullWidthAsciiAndSpace`（`～`） — 変換範囲の上限
- C32: `CharactersTest#toHalfWidthConvertsFullWidthAsciiAndSpace`（全角スペース） — 全角スペース→半角スペース
- C33: `CharactersTest#toHalfWidthLeavesOtherCharactersUnchanged`（`顧客`） — 漢字は不変
- C34: `CharactersTest#toHalfWidthLeavesOtherCharactersUnchanged`（`ｶﾅ`） — 半角カタカナは不変
- C35: `CharactersTest#toHalfWidthLeavesOtherCharactersUnchanged`（`abc`） — 半角英字は不変
- C36: `CharactersTest#toKatakanaConvertsHiraganaOnly`（`さとう顧客ABCー`） — ひらがなのみ変換
- C37: `CharactersTest#toKatakanaConvertsHiraganaOnly`（`ゔぁ`） — `ゔ`・小書き文字も変換

## 3. 変換メモ・抜け漏れ/要確認事項
- 各テストメソッド内の個々のassert(入力文字ごと)は独立した入力パターンのため原則1文字1列に分割した。ただし同一カテゴリの文字を同じループ/連続assertで検証している箇所(`ﾞ`/`ﾟ`、`isWordSeparator`のループ内の文字群、`toHalfWidthLeavesOtherCharactersUnchanged`の文字群)は文字種カテゴリ単位にまとめて1列とした。
- 未網羅: `JAPANESE_COMMON_CHARS`のうち全角の濁点・半濁点(`゛` / `゜`)、ひらがな/カタカナの踊り字(`ゝ`/`ゞ`/`ヽ`/`ヾ`)、`ヶ`等の判定テストがない。`isWordSeparator`でサロゲートペアの記号(絵文字等)や拡張漢字を与えるケースも未検証。
- 未網羅: `toHalfWidth`の変換範囲外の境界(U+FF00、U+FF5F〜)、`toKatakana`の範囲下限(`ぁ` U+3041)・上限(`ゖ` U+3096)と範囲外(`ゟ`等)、空文字列入力が未検証。
- [要確認: `toHalfWidth`/`toKatakana`は`char`単位で処理するため、サロゲートペア文字はそのまま通過する想定(判定系はコードポイント単位とJavadocにあるが、変換系の単位は明記なし)]
