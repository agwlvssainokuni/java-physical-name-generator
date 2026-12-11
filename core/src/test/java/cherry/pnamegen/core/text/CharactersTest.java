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
    void isJapaneseRejectsAsciiAndFullWidthAlphanumerics() {
        assertFalse(Characters.isJapanese('A'));
        assertFalse(Characters.isJapanese('1'));
        assertFalse(Characters.isJapanese('Ａ'));
        assertFalse(Characters.isJapanese('_'));
    }

    @Test
    void toHalfWidthConvertsFullWidthAsciiAndSpace() {
        assertEquals("ID 123!~", Characters.toHalfWidth("ＩＤ　１２３！～"));
    }

    @Test
    void toHalfWidthLeavesOtherCharactersUnchanged() {
        assertEquals("顧客ｶﾅabc", Characters.toHalfWidth("顧客ｶﾅabc"));
    }

    @Test
    void toKatakanaConvertsHiraganaOnly() {
        assertEquals("サトウ顧客ABCー", Characters.toKatakana("さとう顧客ABCー"));
        assertEquals("ヴァ", Characters.toKatakana("ゔぁ"));
    }
}
