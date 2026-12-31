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

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * {@link Segment}列を、英単語列とその由来を持つ{@link Part}の列に変換する。辞書ヒットしたSegmentはその英訳を、
 * 辞書にない日本語のSegmentは{@link RomajiConverter}によって形態素に基づき分けたローマ字の単語列を、辞書にない英数字の
 * Segmentは{@link AsciiTransliterator}によるASCII英数字の単語列を、それぞれ単語として採用する。
 */
public class TranslationResolver {

    private final RomajiConverter romajiConverter;
    private final AsciiTransliterator asciiTransliterator;

    public TranslationResolver(RomajiConverter romajiConverter, AsciiTransliterator asciiTransliterator) {
        this.romajiConverter = romajiConverter;
        this.asciiTransliterator = asciiTransliterator;
    }

    /**
     * {@link Segment}列を変換する。
     *
     * @param segments 論理名を分割した{@link Segment}の列
     * @return {@link Part}の列(論理名での出現順)。辞書にない日本語の{@link Segment}は、単語ごとに分ける
     */
    public List<Part> resolve(List<Segment> segments) {
        return segments.stream().flatMap(this::toParts).toList();
    }

    private Stream<Part> toParts(Segment segment) {
        return switch (segment) {
            case Segment.Matched(String text, DictionaryEntry entry) ->
                    Stream.of(new Part(text, wordsOf(entry), Origin.DICTIONARY));
            case Segment.Japanese(String text) -> romajiConverter.toWords(text).stream()
                    .map(TranslationResolver::romajiPart);
            case Segment.Other(String text) ->
                    Stream.of(new Part(text, asciiTransliterator.toAsciiWords(text), Origin.ALPHANUMERIC));
        };
    }

    private static List<String> wordsOf(DictionaryEntry entry) {
        return Arrays.stream(entry.targetTerm().split(" ", -1))
                .filter(word -> !word.isEmpty())
                .toList();
    }

    private static Part romajiPart(RomajiConverter.Word word) {
        // 読みを推定できない単語は物理名には現れないが、未登録語として検出できるよう内訳には残す
        return new Part(word.text(), word.romaji().isEmpty() ? List.of() : List.of(word.romaji()), Origin.ROMAJI);
    }
}
