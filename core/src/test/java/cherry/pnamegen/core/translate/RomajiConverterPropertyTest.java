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

import cherry.pnamegen.core.text.Characters;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RomajiConverterPropertyTest {

    private final RomajiConverter converter = new RomajiConverter();

    /** 単語に分けたローマ字(読みを推定できない単語は除く)。 */
    private List<String> romajiWords(String text) {
        return converter.toWords(text).stream()
                .map(RomajiConverter.Word::romaji)
                .filter(romaji -> !romaji.isEmpty())
                .toList();
    }

    @Provide
    Arbitrary<String> japaneseText() {
        return Arbitraries.strings()
                .withChars("あいうえおかきくけこさしすせそたちつてとなにぬねのはひふへほまみむめもやゆよらりるれろわをんカタカナ検索顧客名前")
                .ofMinLength(1).ofMaxLength(6);
    }

    @Property
    void everyWordIsNonEmptyLowercaseAsciiLetters(@ForAll("japaneseText") String text) {
        for (String word : romajiWords(text)) {
            assertTrue(word.matches("[a-z]+"), () -> text + " -> " + word);
        }
    }

    @Provide
    Arbitrary<String> hiraganaText() {
        return Arbitraries.strings()
                .withChars("あいうえおかきくけこさしすせそたちつてとなにぬねのはひふへほまみむめもやゆよらりるれろわをんがぎぐげござじずぜぞだでどばびぶべぼぱぴぷぺぽゃゅょっー")
                .ofMinLength(1).ofMaxLength(8);
    }

    /**
     * ひらがなのみの文字列は、語の一部が失われることなく表記どおりの1語になる(全体が助詞・助動詞のみの場合は0語)。
     */
    @Property
    void hiraganaOnlyTextBecomesItsFullRomanizationOrNothing(@ForAll("hiraganaText") String text) {
        List<String> words = romajiWords(text);
        String fullRomanization = KanaRomajiTable.toHepburn(Characters.toKatakana(text));
        assertTrue(words.isEmpty() || words.equals(List.of(fullRomanization)), () -> text + " -> " + words);
    }
}
