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
import cherry.pnamegen.core.dictionary.DictionarySource;
import cherry.pnamegen.core.lookup.DictionaryHolder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WordSegmenterTest {

    private static WordSegmenter segmenterWith(DictionaryEntry... entries) {
        DictionarySource source = () -> List.of(entries);
        return new WordSegmenter(new DictionaryHolder(List.of(source)));
    }

    @Test
    void splitsIntoDictionaryMatchedSegments() {
        WordSegmenter segmenter = segmenterWith(
                new DictionaryEntry("顧客", "customer"),
                new DictionaryEntry("名", "name"));

        List<Segment> segments = segmenter.segment("顧客名");

        assertEquals(2, segments.size());
        assertEquals(new Segment.Matched("顧客", new DictionaryEntry("顧客", "customer")), segments.get(0));
        assertEquals(new Segment.Matched("名", new DictionaryEntry("名", "name")), segments.get(1));
    }

    @Test
    void groupsConsecutiveUnmatchedJapaneseCharactersIntoOneSegment() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));

        List<Segment> segments = segmenter.segment("検索機能");

        assertEquals(List.of(new Segment.Japanese("検索機能")), segments);
    }

    @Test
    void groupsConsecutiveUnmatchedAlphanumericCharactersIntoOneSegment() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));

        List<Segment> segments = segmenter.segment("ABC123");

        assertEquals(List.of(new Segment.Other("ABC123")), segments);
    }

    @Test
    void keepsIterationMarkAndSurrogatePairKanjiInsideJapaneseRun() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));

        assertEquals(List.of(new Segment.Japanese("佐々木")), segmenter.segment("佐々木"));
        assertEquals(List.of(new Segment.Japanese("𠮷野家")), segmenter.segment("𠮷野家"));
        assertEquals(List.of(new Segment.Japanese("ｶﾅﾒｲ")), segmenter.segment("ｶﾅﾒｲ"));
    }

    @Test
    void neverSplitsASurrogatePair() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));

        assertEquals(List.of(new Segment.Other("AB"), new Segment.Japanese("𠮷")), segmenter.segment("AB𠮷"));
    }

    @Test
    void dropsSpacesAndSymbolsAndSplitsWordsThere() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));

        assertEquals(List.of(
                new Segment.Matched("顧客", new DictionaryEntry("顧客", "customer")),
                new Segment.Japanese("名")), segmenter.segment("顧客 名"));
        assertEquals(List.of(new Segment.Japanese("単価"), new Segment.Japanese("円")), segmenter.segment("単価（円）"));
        assertEquals(List.of(new Segment.Japanese("データ"), new Segment.Japanese("ベース")),
                segmenter.segment("データ・ベース"));
        assertEquals(List.of(new Segment.Other("user"), new Segment.Other("id")), segmenter.segment("user.id"));
        assertEquals(List.of(new Segment.Other("C")), segmenter.segment("C++"));
    }

    @Test
    void separatorOnlyInputProducesNoSegments() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));

        assertEquals(List.of(), segmenter.segment(" ・()/ "));
    }

    @Test
    void dictionaryEntryContainingSymbolsTakesPrecedenceOverSeparators() {
        DictionaryEntry cpp = new DictionaryEntry("C++", "cpp");
        WordSegmenter segmenter = segmenterWith(cpp);

        assertEquals(List.of(new Segment.Matched("C++", cpp), new Segment.Japanese("言語")),
                segmenter.segment("C++言語"));
    }

    @Test
    void splitsAtBoundaryBetweenDifferentCharacterClasses() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));

        List<Segment> segments = segmenter.segment("顧客ABC");

        assertEquals(List.of(
                new Segment.Matched("顧客", new DictionaryEntry("顧客", "customer")),
                new Segment.Other("ABC")), segments);
    }

    @Test
    void concatenationOfSegmentsEqualsOriginalInput() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));
        String input = "顧客ABC検索123";

        List<Segment> segments = segmenter.segment(input);

        StringBuilder rebuilt = new StringBuilder();
        segments.forEach(s -> rebuilt.append(s.text()));
        assertEquals(input, rebuilt.toString());
    }

    @Test
    void dictionaryWordStartingInsideAnUnmatchedRunCutsTheRun() {
        DictionaryEntry customer = new DictionaryEntry("顧客", "customer");
        WordSegmenter segmenter = segmenterWith(customer);

        assertEquals(List.of(new Segment.Japanese("検索"), new Segment.Matched("顧客", customer)),
                segmenter.segment("検索顧客"));
    }

    @Test
    void prefersTheLongestDictionaryMatch() {
        DictionaryEntry customerName = new DictionaryEntry("顧客名", "customer name");
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"), customerName);

        assertEquals(List.of(new Segment.Matched("顧客名", customerName)), segmenter.segment("顧客名"));
    }

    @Test
    void matchedSegmentKeepsTheOriginalNotationOfTheInput() {
        DictionaryEntry id = new DictionaryEntry("ID", "ID");
        WordSegmenter segmenter = segmenterWith(id);

        assertEquals(List.of(new Segment.Matched("ＩＤ", id)), segmenter.segment("ＩＤ"));
    }

    @Test
    void groupsNonAsciiAlphanumericsIntoOtherSegment() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));

        assertEquals(List.of(new Segment.Other("ＡＢＣ１２３")), segmenter.segment("ＡＢＣ１２３"));
        assertEquals(List.of(new Segment.Other("café")), segmenter.segment("café"));
        assertEquals(List.of(new Segment.Other("αβ")), segmenter.segment("αβ"));
    }

    @Test
    void keepsLongVowelMarkAndShimeInsideJapaneseRun() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));

        assertEquals(List.of(new Segment.Japanese("ユーザー")), segmenter.segment("ユーザー"));
        assertEquals(List.of(new Segment.Japanese("〆切日")), segmenter.segment("〆切日"));
    }

    @Test
    void emptyInputProducesNoSegments() {
        WordSegmenter segmenter = segmenterWith(new DictionaryEntry("顧客", "customer"));

        assertEquals(List.of(), segmenter.segment(""));
    }
}
