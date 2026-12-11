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

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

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
    void replacesArchaicGreekLettersWithTheirNames() {
        // 古代の文字はICU4Jの翻字でもASCIIにならず、以前は黙って消えていた
        assertEquals(List.of("digamma"), words("ϝ"));
        assertEquals(List.of("digamma"), words("Ϝ"));
        assertEquals(List.of("koppa", "koppa"), words("ϙϟ"));
        assertEquals(List.of("sampi"), words("ϡ"));
        assertEquals(List.of("stigma"), words("ϛ"));
        assertEquals(List.of("san"), words("ϻ"));
        assertEquals(List.of("sho"), words("ϸ"));
        assertEquals(List.of("heta"), words("ͱ"));
    }

    @Test
    void namesGreekLettersMissingFromTheTableFromTheirUnicodeNames() {
        assertEquals(List.of("yot"), words("ϳ"));
        assertEquals(List.of("kai"), words("ϗ"));
        assertEquals("archaickoppa", AsciiTransliterator.nameFromUnicodeName('ϙ'));
    }

    @Test
    void neverDropsAnyGreekLetter() {
        // Unicodeのギリシャ文字(用字がGREEKの文字)すべてについて、ASCII英数字の名前が少なくとも1語得られる。
        // ただし、NFKC正規化で文字が残らないもの(例: U+037A「ͺ」イオタ下書き→空白+結合記号)は、
        // 文字ではなく付加記号として扱われるため対象外とする
        for (int codePoint = 0; codePoint <= Character.MAX_CODE_POINT; codePoint++) {
            String text = Character.toString(codePoint);
            if (Character.UnicodeScript.of(codePoint) != Character.UnicodeScript.GREEK
                    || !Character.isLetter(codePoint)
                    || Normalizer.normalize(text, Normalizer.Form.NFKC).codePoints().noneMatch(Character::isLetter)) {
                continue;
            }
            String label = "U+" + Integer.toHexString(codePoint).toUpperCase(Locale.ROOT) + " " + text;
            List<String> words = words(text);
            assertFalse(words.isEmpty(), label);
            for (String word : words) {
                assertTrue(word.matches("[A-Za-z0-9]+"), label + " -> " + word);
            }
        }
    }

    @Test
    void splitsWordsAtNonAlphanumericsProducedByTransliteration() {
        // 「한국어」は翻字すると"hangug-eo"となり、ハイフンで単語が分かれる
        assertEquals(List.of("hangug", "eo"), words("한국어"));
    }
}
