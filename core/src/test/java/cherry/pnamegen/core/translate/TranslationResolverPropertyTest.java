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

import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.segment.Segment;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TranslationResolverPropertyTest {

    private final TranslationResolver resolver = new TranslationResolver(new RomajiConverter());

    @Provide
    Arbitrary<List<Segment>> segment() {
        Arbitrary<Segment> matchedSingleWord = Arbitraries.of("customer", "name", "order")
                .map(word -> new Segment("x", Optional.of(new DictionaryEntry("x", word, 0)), false));
        Arbitrary<Segment> matchedMultiWord = Arbitraries.of("date time", "unit price")
                .map(phrase -> new Segment("x", Optional.of(new DictionaryEntry("x", phrase, 0)), false));
        Arbitrary<Segment> unmatchedJapanese = Arbitraries.of("さとう", "けんさく", "とうきょう")
                .map(text -> new Segment(text, Optional.empty(), true));
        Arbitrary<Segment> unmatchedAlphanumeric = Arbitraries.of("ABC", "123", "XY9")
                .map(text -> new Segment(text, Optional.empty(), false));
        return Arbitraries.oneOf(matchedSingleWord, matchedMultiWord, unmatchedJapanese, unmatchedAlphanumeric)
                .list().ofMinSize(1).ofMaxSize(5);
    }

    @Property
    void nonEmptySegmentListProducesNonEmptyWordList(
            @ForAll("segment") List<Segment> segments) {
        List<String> words = resolver.resolve(segments);
        assertFalse(words.isEmpty());
        assertTrue(words.size() >= segments.size());
    }
}
