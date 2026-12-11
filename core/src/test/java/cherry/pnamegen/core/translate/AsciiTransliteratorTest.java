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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AsciiTransliteratorTest {

    private final AsciiTransliterator transliterator = new AsciiTransliterator();

    private List<String> words(String text) {
        return transliterator.toAsciiWords(text);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            // ASCII・全角英数字・互換文字
            "ID123 | ID123",
            "ＩＤ１２３ | ID123",
            "ﬁle | file",
            // アクセント付き・特殊なラテン文字
            "café | cafe",
            "Zürich | Zurich",
            "Straße | Strasse",
            "ÆON | AEON",
            "Łódź | Lodz",
            "Ørsted | Orsted",
            // キリル文字(硬音記号・軟音記号は単語を分断しない)
            "Москва | Moskva",
            "Объём | Obem",
            "Мысль | Mysl",
            // ハングル
            "한국 | hangug",
    })
    void transliteratesToASingleAsciiWord(String text, String expected) {
        assertEquals(List.of(expected), words(text));
    }

    @Test
    void replacesEachGreekLetterWithItsNameAsASeparateWord() {
        assertEquals(List.of("alpha"), words("α"));
        assertEquals(List.of("delta", "T"), words("ΔT"));
        assertEquals(List.of("alpha", "beta"), words("αβ"));
        assertEquals(List.of("omega"), words("Ω"));
        assertEquals(List.of("x", "sigma", "y"), words("xΣy"));
    }

    @Test
    void handlesGreekVariantsAccentsAndMicroSign() {
        assertEquals(List.of("theta"), words("ϑ"));
        assertEquals(List.of("phi"), words("ϕ"));
        assertEquals(List.of("sigma"), words("ς"));
        assertEquals(List.of("alpha"), words("ά"));
        // マイクロ記号(U+00B5)はNFKC正規化でギリシャ文字のμになる
        assertEquals(List.of("mu", "m"), words("µm"));
    }

    @Test
    void producesOnlyAsciiAlphanumericWords() {
        List<String> words = words("Ελλάδαمرحبا서울Ωmega");
        // 空のリストでも下のループは成立してしまうため、単語が得られていることを先に確かめる
        assertFalse(words.isEmpty());
        for (String word : words) {
            assertEquals(true, word.matches("[A-Za-z0-9]+"), word);
        }
    }

    @Test
    void replacesGreekVariantEpsilonWithItsName() {
        assertEquals(List.of("epsilon"), words("ϵ"));
    }

    @Test
    void emptyTextProducesNoWords() {
        assertEquals(List.of(), words(""));
    }

    @Test
    void greekLetterWithoutANameFallsBackToTransliteration() {
        // 「ϻ」(U+03FB、サン)は名前の対応表にないため、ICU4Jの翻字によりASCIIにする
        List<String> words = words("ϻ");
        assertFalse(words.isEmpty());
        for (String word : words) {
            assertTrue(word.matches("[A-Za-z0-9]+"), word);
        }
    }

    @Test
    void splitsWordsAtNonAlphanumericsProducedByTransliteration() {
        // 「한국어」は翻字すると"hangug-eo"となり、ハイフンで単語が分かれる
        assertEquals(List.of("hangug", "eo"), words("한국어"));
    }
}
