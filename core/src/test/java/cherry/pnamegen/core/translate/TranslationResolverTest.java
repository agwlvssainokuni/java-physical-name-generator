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
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TranslationResolverTest {

    private final TranslationResolver resolver = new TranslationResolver(new RomajiConverter());

    @Test
    void splitsMultiWordTargetTermIntoSeparateWords() {
        Segment segment = new Segment("日時", Optional.of(new DictionaryEntry("日時", "date time", 0)), true);

        List<String> words = resolver.resolve(List.of(segment));

        assertEquals(List.of("date", "time"), words);
    }

    @Test
    void fallsBackToRomajiForUnmatchedJapaneseSegment() {
        Segment segment = new Segment("さとう", Optional.empty(), true);

        List<String> words = resolver.resolve(List.of(segment));

        assertEquals(List.of("satou"), words);
    }

    @Test
    void normalizesFullWidthAlphanumericPassthroughToHalfWidth() {
        Segment segment = new Segment("ＩＤ", Optional.empty(), false);

        List<String> words = resolver.resolve(List.of(segment));

        assertEquals(List.of("ID"), words);
    }
}
