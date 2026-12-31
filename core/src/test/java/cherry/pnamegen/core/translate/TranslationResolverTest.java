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

import cherry.pnamegen.core.ConversionResult.Origin;
import cherry.pnamegen.core.ConversionResult.Part;
import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.segment.Segment;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TranslationResolverTest {

    private final TranslationResolver resolver = new TranslationResolver(new RomajiConverter(), new AsciiTransliterator());

    private List<String> resolveToWords(List<Segment> segments) {
        return resolver.resolve(segments).stream().flatMap(part -> part.words().stream()).toList();
    }

    @Test
    void splitsMultiWordTargetTermIntoSeparateWords() {
        Segment segment = new Segment.Matched("日時", new DictionaryEntry("日時", "date time"));

        List<String> words = resolveToWords(List.of(segment));

        assertEquals(List.of("date", "time"), words);
    }

    @Test
    void fallsBackToRomajiForUnmatchedJapaneseSegment() {
        Segment segment = new Segment.Japanese("さとう");

        List<String> words = resolveToWords(List.of(segment));

        assertEquals(List.of("satou"), words);
    }

    @Test
    void dropsJapaneseSegmentWhoseReadingCannotBeEstimated() {
        // 「𠮷」は形態素解析辞書に読みがないため、ローマ字が空になる
        List<String> words = resolveToWords(List.of(new Segment.Japanese("𠮷"), new Segment.Other("ID")));

        assertEquals(List.of("ID"), words);
    }

    @Test
    void normalizesFullWidthAlphanumericPassthroughToHalfWidth() {
        Segment segment = new Segment.Other("ＩＤ");

        List<String> words = resolveToWords(List.of(segment));

        assertEquals(List.of("ID"), words);
    }

    @Test
    void ignoresExtraSpacesInTargetTerm() {
        Segment segment = new Segment.Matched("日時", new DictionaryEntry("日時", " date  time "));

        assertEquals(List.of("date", "time"), resolveToWords(List.of(segment)));
    }

    @Test
    void emptySegmentListProducesNoWords() {
        assertEquals(List.of(), resolveToWords(List.of()));
    }

    @Test
    void keepsCaseOfDictionaryTargetTerm() {
        // 大文字小文字の整形はCaseFormatterが担うため、この段階では辞書の表記のまま
        Segment segment = new Segment.Matched("ＩＤ", new DictionaryEntry("ID", "ID"));

        assertEquals(List.of("ID"), resolveToWords(List.of(segment)));
    }

    @Test
    void partsKeepSegmentOrderAndOrigin() {
        List<Part> parts = resolver.resolve(List.of(
                new Segment.Matched("日時", new DictionaryEntry("日時", "date time")),
                new Segment.Japanese("の検索機能"),
                new Segment.Other("ＩＤ")));

        // 日本語は単語ごとに分かれ、助詞は含まない
        assertEquals(List.of(
                new Part("日時", List.of("date", "time"), Origin.DICTIONARY),
                new Part("検索", List.of("kensaku"), Origin.ROMAJI),
                new Part("機能", List.of("kinou"), Origin.ROMAJI),
                new Part("ＩＤ", List.of("ID"), Origin.ALPHANUMERIC)), parts);
    }

    @Test
    void unreadableJapaneseIsKeptAsPartWithoutWords() {
        assertEquals(List.of(new Part("𠮷", List.of(), Origin.ROMAJI)),
                resolver.resolve(List.of(new Segment.Japanese("𠮷"))));
    }
}
