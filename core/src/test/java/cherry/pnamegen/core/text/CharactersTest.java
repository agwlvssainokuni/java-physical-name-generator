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
}
