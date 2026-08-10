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

package cherry.pnamegen.core.segment;

import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionaryHolder;
import cherry.pnamegen.core.dictionary.DictionarySource;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WordSegmenterPropertyTest {

    private final WordSegmenter segmenter = new WordSegmenter(new DictionaryHolder(List.of(fixedDictionary())));

    private static DictionarySource fixedDictionary() {
        return () -> List.of(
                new DictionaryEntry("顧客", "customer", 0),
                new DictionaryEntry("名", "name", 1),
                new DictionaryEntry("ID", "ID", 2));
    }

    @Provide
    Arbitrary<String> mixedText() {
        Arbitrary<String> kanjiHiraganaKatakana = Arbitraries.strings()
                .withChars("顧客名検索機能さとうカタカナ")
                .ofMinLength(0).ofMaxLength(4);
        Arbitrary<String> alphanumeric = Arbitraries.strings()
                .withCharRange('A', 'Z').ofMinLength(0).ofMaxLength(4);
        return Arbitraries.oneOf(kanjiHiraganaKatakana, alphanumeric).list().ofMinSize(1).ofMaxSize(5)
                .map(parts -> String.join("", parts));
    }

    @Property
    void concatenationOfSegmentTextsEqualsOriginalInput(@ForAll("mixedText") String input) {
        if (input.isEmpty()) {
            return;
        }
        List<Segment> segments = segmenter.segment(input);
        StringBuilder rebuilt = new StringBuilder();
        segments.forEach(s -> rebuilt.append(s.text()));
        assertEquals(input, rebuilt.toString());
    }

    @Property
    void noSegmentHasEmptyText(@ForAll("mixedText") String input) {
        if (input.isEmpty()) {
            return;
        }
        List<Segment> segments = segmenter.segment(input);
        segments.forEach(s -> assertFalse(s.text().isEmpty()));
    }
}
