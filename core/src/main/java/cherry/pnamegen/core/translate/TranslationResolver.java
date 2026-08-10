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

import java.util.ArrayList;
import java.util.List;

/**
 * {@link Segment}列を英単語列に変換する。辞書ヒットしたSegmentはその英訳を、辞書にない日本語の
 * Segmentは{@link RomajiConverter}によるローマ字を、辞書にない英数字のSegmentは半角に正規化した
 * うえでそのままを、それぞれ単語として採用する。
 */
public class TranslationResolver {

    private final RomajiConverter romajiConverter;

    public TranslationResolver(RomajiConverter romajiConverter) {
        this.romajiConverter = romajiConverter;
    }

    public List<String> resolve(List<Segment> segments) {
        List<String> words = new ArrayList<>();
        for (Segment segment : segments) {
            if (segment.matchedEntry().isPresent()) {
                DictionaryEntry entry = segment.matchedEntry().get();
                for (String word : entry.targetTerm().split(" ")) {
                    if (!word.isEmpty()) {
                        words.add(word);
                    }
                }
            } else if (segment.japanese()) {
                words.add(romajiConverter.toRomaji(segment.text()));
            } else {
                words.add(toHalfWidth(segment.text()));
            }
        }
        return words;
    }

    private static String toHalfWidth(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '！' && c <= '～') {
                sb.append((char) (c - 0xFEE0));
            } else if (c == '　') {
                sb.append(' ');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
