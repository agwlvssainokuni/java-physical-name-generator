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

import static org.junit.jupiter.api.Assertions.assertTrue;

class TranslationResolverPropertyTest {

    private final TranslationResolver resolver = new TranslationResolver(new RomajiConverter(), new AsciiTransliterator());

    private List<String> resolveToWords(List<Segment> segments) {
        return resolver.resolve(segments).stream().flatMap(part -> part.words().stream()).toList();
    }

    @Provide
    Arbitrary<List<Segment>> segment() {
        Arbitrary<Segment> matchedSingleWord = Arbitraries.of("customer", "name", "order")
                .map(word -> new Segment.Matched("x", new DictionaryEntry("x", word)));
        Arbitrary<Segment> matchedMultiWord = Arbitraries.of("date time", "unit price")
                .map(phrase -> new Segment.Matched("x", new DictionaryEntry("x", phrase)));
        // 助詞のみ(の)・読みを推定できない文字(𠮷)のように、単語を生まない日本語も含める
        Arbitrary<Segment> unmatchedJapanese = Arbitraries.of("さとう", "けんさく", "とうきょう", "検索機能", "の", "𠮷")
                .map(Segment.Japanese::new);
        // ギリシャ文字のように、1つの部分から複数の単語を生む英数字も含める
        Arbitrary<Segment> unmatchedAlphanumeric = Arbitraries.of("ABC", "123", "XY9", "ＩＤ", "café", "ΔT", "αβ")
                .map(Segment.Other::new);
        return Arbitraries.oneOf(matchedSingleWord, matchedMultiWord, unmatchedJapanese, unmatchedAlphanumeric)
                .list().ofMinSize(1).ofMaxSize(5);
    }

    /**
     * どの単語も空でないASCII英数字であり、辞書にヒットした部分・英数字の部分はそれぞれ1語以上を必ず生む
     * (日本語の部分は、助詞のみ・読みを推定できない文字のみの場合に0語となり得る)。
     */
    @Property
    void everyWordIsAsciiAndMatchedOrAlphanumericSegmentsAlwaysProduceWords(
            @ForAll("segment") List<Segment> segments) {
        List<String> words = resolveToWords(segments);

        words.forEach(word -> assertTrue(word.matches("[A-Za-z0-9]+"), word));
        long wordProducingSegments = segments.stream()
                .filter(s -> s instanceof Segment.Matched || s instanceof Segment.Other)
                .count();
        assertTrue(words.size() >= wordProducingSegments, () -> segments + " -> " + words);
    }
}
