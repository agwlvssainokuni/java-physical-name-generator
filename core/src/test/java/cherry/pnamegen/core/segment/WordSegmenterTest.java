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

import cherry.pnamegen.core.dictionary.Dictionary;
import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionaryHolder;
import cherry.pnamegen.core.dictionary.DictionarySource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WordSegmenterTest {

    private static WordSegmenter segmenterWith(DictionaryEntry... entries) {
        DictionarySource source = () -> List.of(entries);
        return new WordSegmenter(new DictionaryHolder(List.of(source)));
    }

    @Test
    void splitsIntoDictionaryMatchedSegments() {
        WordSegmenter segmenter = segmenterWith(
                new DictionaryEntry("顧客", "customer", 0),
                new DictionaryEntry("名", "name", 1));

        List<Segment> segments = segmenter.segment("顧客名");

        assertEquals(2, segments.size());
        assertEquals("顧客", segments.get(0).text());
        assertTrue(segments.get(0).matchedEntry().isPresent());
        assertEquals("名", segments.get(1).text());
        assertTrue(segments.get(1).matchedEntry().isPresent());
    }

    @Test
    void groupsConsecutiveUnmatchedJapaneseCharactersIntoOneSegment() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer", 0));

        List<Segment> segments = segmenter.segment("検索機能");

        assertEquals(1, segments.size());
        assertEquals("検索機能", segments.get(0).text());
        assertTrue(segments.get(0).matchedEntry().isEmpty());
        assertTrue(segments.get(0).japanese());
    }

    @Test
    void groupsConsecutiveUnmatchedAlphanumericCharactersIntoOneSegment() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer", 0));

        List<Segment> segments = segmenter.segment("ABC123");

        assertEquals(1, segments.size());
        assertEquals("ABC123", segments.get(0).text());
        assertTrue(segments.get(0).matchedEntry().isEmpty());
        assertFalse(segments.get(0).japanese());
    }

    @Test
    void splitsAtBoundaryBetweenDifferentCharacterClasses() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer", 0));

        List<Segment> segments = segmenter.segment("顧客ABC");

        assertEquals(2, segments.size());
        assertEquals("顧客", segments.get(0).text());
        assertEquals("ABC", segments.get(1).text());
    }

    @Test
    void concatenationOfSegmentsEqualsOriginalInput() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer", 0));
        String input = "顧客ABC検索123";

        List<Segment> segments = segmenter.segment(input);

        StringBuilder rebuilt = new StringBuilder();
        segments.forEach(s -> rebuilt.append(s.text()));
        assertEquals(input, rebuilt.toString());
    }
}
