/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cherry.pnamegen.core.translate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RomajiConverterTest {

    private final RomajiConverter converter = new RomajiConverter();

    /** 単語に分けたローマ字(読みを推定できない単語は除く)。 */
    private List<String> romajiWords(String text) {
        return converter.toWords(text).stream()
                .map(RomajiConverter.Word::romaji)
                .filter(romaji -> !romaji.isEmpty())
                .toList();
    }

    /** 単語に分けずに連結したローマ字(単語分割を検証対象としないテスト用)。 */
    private String romaji(String text) {
        return String.join("", romajiWords(text));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "検索機能 | kensaku kinou",
            "社員番号 | shain bangou",
            "最終更新日時 | saishuu koushin nichiji",
            "ユーザー情報 | yuuzaa jouhou",
            // 接尾辞は先行する語につなげる
            "顧客名 | kokyakumei",
            "取引先担当者 | torihikisaki tantousha",
            "東京都 | toukyouto",
            "処理済み | shorizumi",
            // 接頭詞は後続の語につなげる
            "未処理 | mishori",
            "旧住所 | kyuujuusho",
            // 連続する数詞は1語にまとめる
            "第一営業部 | daiichi eigyoubu",
            // 助詞は除去し、単語の区切りとする
            "商品の価格 | shouhin kakaku",
    })
    void splitsIntoWordsByMorpheme(String text, String expectedWords) {
        assertEquals(List.of(expectedWords.split(" ")), romajiWords(text));
    }

    @Test
    void particleOnlyTextProducesNoWords() {
        assertEquals(List.of(), romajiWords("の"));
        assertEquals(List.of(), romajiWords("からの"));
        assertEquals(List.of(), romajiWords("での"));
    }

    @ParameterizedTest
    @CsvSource({
            // 形態素解析では語の一部が助詞・助動詞と判定され、以前は「mi」「motsu」「hon」のように壊れていた
            "てがみ, tegami",
            "にもつ, nimotsu",
            "ほんや, honya",
            "もとや, motoya",
            "やおや, yaoya",
            "ふりがな, furigana",
            "さとう, satou",
    })
    void hiraganaOnlyTextBecomesASingleWordAsWritten(String hiragana, String expected) {
        assertEquals(List.of(expected), romajiWords(hiragana));
    }

    @Test
    void hiraganaOnlyTextIsNotSplitEvenIfItContainsParticles() {
        // ひらがなのみの文字列は形態素で分けない(助詞を判別して分けることはしない)
        assertEquals(List.of("shouhinnokakaku"), romajiWords("しょうひんのかかく"));
    }

    @Test
    void unreadableCharacterIsDroppedWithoutBreakingOtherWords() {
        assertEquals(List.of("noya"), romajiWords("𠮷野家"));
    }

    @Test
    void eachWordKeepsItsOriginalText() {
        // 助詞は含まず、接頭詞・接尾辞は結合した語の表記になる
        assertEquals(List.of(
                new RomajiConverter.Word("未処理", "mishori"),
                new RomajiConverter.Word("取引先", "torihikisaki")), converter.toWords("未処理の取引先"));
        assertEquals(List.of(new RomajiConverter.Word("てがみ", "tegami")), converter.toWords("てがみ"));
        // 後続の語がない接頭詞
        assertEquals(List.of(new RomajiConverter.Word("未", "mi")), converter.toWords("未"));
        // 表記はNFKC正規化後のもの(半角カタカナは全角になる)
        assertEquals(List.of(new RomajiConverter.Word("カナ", "kana")), converter.toWords("ｶﾅ"));
    }

    @Test
    void unreadableWordIsKeptWithEmptyRomaji() {
        assertEquals(List.of(new RomajiConverter.Word("𠮷", "")), converter.toWords("𠮷"));
    }

    @Test
    void convertsHiraganaToHepburnRomaji() {
        assertEquals("satou", romaji("さとう"));
    }

    @Test
    void convertsKanjiViaEstimatedReading() {
        assertEquals("kensaku", romaji("検索"));
    }

    @ParameterizedTest
    @CsvSource({
            "ファイル, fairu",
            "フォーム, foomu",
            "ウィンドウ, windou",
            "ウェブ, webu",
            "ヴァイオリン, vaiorin",
            "ディスク, disuku",
            "パーティー, paatii",
            "チェック, chekku",
            "シェア, shea",
            "ジェット, jetto",
            "ツァー, tsaa",
            "クォーツ, kwootsu",
    })
    void convertsForeignSoundsWrittenWithSmallKana(String katakana, String expected) {
        assertEquals(expected, romaji(katakana));
    }

    @Test
    void geminateConsonantBeforeChIsWrittenAsT() {
        assertEquals("matchi", romaji("マッチ"));
        assertEquals("kitchin", romaji("キッチン"));
    }

    @Test
    void lonelySmallKanaIsNotDropped() {
        assertEquals("a", romaji("ァ"));
        assertEquals("yu", romaji("ュ"));
    }

    @Test
    void normalizesHalfWidthKatakanaBeforeConversion() {
        assertEquals("kana", romaji("ｶﾅ"));
        assertEquals("gaido", romaji("ｶﾞｲﾄﾞ"));
    }

    @Test
    void convertsKanjiWithIterationMark() {
        assertEquals("sasaki", romaji("佐々木"));
    }

    @Test
    void convertsMultiKanjiWordViaEstimatedReading() {
        assertEquals("toukyouto", romaji("東京都"));
    }

    @Test
    void prefixWithoutFollowingWordBecomesAWordByItself() {
        assertEquals(List.of("mi"), romajiWords("未"));
    }

    @Test
    void auxiliaryVerbIsRemovedAndSeparatesWords() {
        // 「です」「な」は助動詞
        assertEquals(List.of("sakujozumi"), romajiWords("削除済みです"));
        assertEquals(List.of("hitsuyou", "koumoku"), romajiWords("必要な項目"));
    }

    @Test
    void joinsPrefixAndConsecutiveNumeralsIntoOneWord() {
        assertEquals(List.of("daijuuni"), romajiWords("第十二"));
    }

    @ParameterizedTest
    @CsvSource({
            "キャンセル, kyanseru",
            "ショウ, shou",
            "リョウ, ryou",
            "ニュース, nyuusu",
    })
    void convertsYoonDigraphs(String katakana, String expected) {
        assertEquals(expected, romaji(katakana));
    }

    @Test
    void convertsWoAndVu() {
        assertEquals("o", romaji("ヲ"));
        assertEquals("vu", romaji("ヴ"));
    }

    @Test
    void geminateMarkWithoutFollowingConsonantDoublesNothing() {
        assertEquals("ma", romaji("マッ")); // 語末
        assertEquals("kao", romaji("カッオ")); // 母音の前
    }

    @ParameterizedTest
    @CsvSource({
            // 「ン」の後に母音・ヤ行が続いてもアポストロフィで区別しない(識別子に使えないため)。読みが曖昧になるのは仕様
            "金融, kinyuu",
            "千円, senen",
            "原因, genin",
            "単位, tani",
    })
    void syllabicNBeforeVowelOrYIsWrittenAsPlainN(String text, String expected) {
        assertEquals(expected, romaji(text));
    }

    @Test
    void longVowelMarkAfterSyllabicNAddsNothing() {
        assertEquals("an", romaji("アンー"));
    }

    @Test
    void skipsCharactersNotInTheTable() {
        assertEquals("ai", romaji("ア・イ"));
    }
}
