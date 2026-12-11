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

package cherry.pnamegen.core.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CharactersTest {

    @Test
    void isJapaneseAcceptsHiraganaKatakanaAndKanji() {
        assertTrue(Characters.isJapanese('あ'));
        assertTrue(Characters.isJapanese('ア'));
        assertTrue(Characters.isJapanese('ー'));
        assertTrue(Characters.isJapanese('漢'));
    }

    @Test
    void isJapaneseAcceptsIterationMarksAndKanjiOutsideTheBasicBlock() {
        assertTrue(Characters.isJapanese('々'));
        assertTrue(Characters.isJapanese('〆'));
        assertTrue(Characters.isJapanese('〇'));
        assertTrue(Characters.isJapanese('㐂')); // CJK統合漢字拡張A
        assertTrue(Characters.isJapanese("𠮷".codePointAt(0))); // CJK統合漢字拡張B(サロゲートペア)
        assertTrue(Characters.isJapanese('﨑')); // CJK互換漢字
    }

    @Test
    void isJapaneseAcceptsHalfWidthKatakanaAndSoundMarks() {
        assertTrue(Characters.isJapanese('ｶ'));
        assertTrue(Characters.isJapanese('ｰ'));
        assertTrue(Characters.isJapanese('ﾞ'));
        assertTrue(Characters.isJapanese('ﾟ'));
        assertTrue(Characters.isJapanese('ㇰ')); // カタカナ拡張(小書き)
    }

    @Test
    void isJapaneseRejectsAsciiAndFullWidthAlphanumerics() {
        assertFalse(Characters.isJapanese('A'));
        assertFalse(Characters.isJapanese('1'));
        assertFalse(Characters.isJapanese('Ａ'));
        assertFalse(Characters.isJapanese('_'));
        assertFalse(Characters.isJapanese(' '));
        assertFalse(Characters.isJapanese('('));
        assertFalse(Characters.isJapanese('、'));
    }

    @Test
    void isWordSeparatorAcceptsSpacesSymbolsAndMiddleDot() {
        for (char c : " 　-_./()（）・、。!+&".toCharArray()) {
            assertTrue(Characters.isWordSeparator(c), () -> "U+" + Integer.toHexString(c));
        }
    }

    @Test
    void isWordSeparatorRejectsJapaneseAndAlphanumerics() {
        for (char c : "あアｱ漢々ーA1Ａ１".toCharArray()) {
            assertFalse(Characters.isWordSeparator(c), () -> "U+" + Integer.toHexString(c));
        }
    }

    @Test
    void toHalfWidthConvertsFullWidthAsciiAndSpace() {
        assertEquals('I', Characters.toHalfWidth('Ｉ'));
        assertEquals('1', Characters.toHalfWidth('１'));
        assertEquals('!', Characters.toHalfWidth('！'));
        assertEquals('~', Characters.toHalfWidth('～'));
        assertEquals(' ', Characters.toHalfWidth('　'));
    }

    @Test
    void toHalfWidthLeavesOtherCharactersUnchanged() {
        for (char c : "顧客ｶﾅabc".toCharArray()) {
            assertEquals(c, Characters.toHalfWidth(c));
        }
    }

    @Test
    void toKatakanaConvertsHiraganaOnly() {
        assertEquals("サトウ顧客ABCー", Characters.toKatakana("さとう顧客ABCー"));
        assertEquals("ヴァ", Characters.toKatakana("ゔぁ"));
    }

    @Test
    void isJapaneseAcceptsSoundMarksIterationMarksAndSmallKe() {
        for (char c : "゛゜ゝゞヽヾヶ".toCharArray()) {
            assertTrue(Characters.isJapanese(c), () -> "U+" + Integer.toHexString(c));
        }
    }

    @Test
    void isWordSeparatorJudgesSurrogatePairsByCodePoint() {
        assertTrue(Characters.isWordSeparator("😀".codePointAt(0))); // 絵文字(サロゲートペア)
        assertFalse(Characters.isWordSeparator("𠮷".codePointAt(0))); // CJK統合漢字拡張B(サロゲートペア)
    }

    @Test
    void toHalfWidthConvertsOnlyTheFullWidthAsciiRange() {
        // 全角ASCIIはU+FF01〜U+FF5E
        assertEquals('\uFF00', Characters.toHalfWidth('\uFF00'));
        assertEquals('!', Characters.toHalfWidth('\uFF01'));
        assertEquals('~', Characters.toHalfWidth('\uFF5E'));
        assertEquals('\uFF5F', Characters.toHalfWidth('\uFF5F'));
    }

    @Test
    void toKatakanaConvertsTheWholeHiraganaRange() {
        // ひらがなはU+3041〜U+3096
        assertEquals("ァ", Characters.toKatakana("ぁ"));
        assertEquals("ヶ", Characters.toKatakana("ゖ"));
        assertEquals("ゟ", Characters.toKatakana("ゟ")); // U+309F(より)は対象外
        assertEquals("", Characters.toKatakana(""));
    }

    @Test
    void conversionsLeaveSurrogatePairsIntact() {
        // 変換はchar単位だが、サロゲートペア(拡張漢字・絵文字)は変換の範囲外のため、分断されずにそのまま残る
        assertEquals("𠮷野家", Characters.toKatakana("𠮷野家"));
        String kichi = "𠮷";
        assertEquals(kichi.charAt(0), Characters.toHalfWidth(kichi.charAt(0)));
        assertEquals(kichi.charAt(1), Characters.toHalfWidth(kichi.charAt(1)));
    }
}
