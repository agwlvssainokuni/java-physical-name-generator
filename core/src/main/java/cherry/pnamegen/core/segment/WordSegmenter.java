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
import cherry.pnamegen.core.text.Characters;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 入力文字列を、辞書に対する最長一致法で{@link Segment}列に分割する。
 * 辞書にヒットしない文字が連続する場合、同じ文字種(日本語 or それ以外)が続く間はまとめて1つの
 * {@link Segment}にする。
 */
public class WordSegmenter {

    private final DictionaryHolder dictionaryHolder;

    public WordSegmenter(DictionaryHolder dictionaryHolder) {
        this.dictionaryHolder = dictionaryHolder;
    }

    public List<Segment> segment(String input) {
        List<Segment> result = new ArrayList<>();
        Dictionary dictionary = dictionaryHolder.current();
        int index = 0;
        int length = input.length();
        while (index < length) {
            Optional<DictionaryEntry> match = dictionary.longestMatch(input, index);
            if (match.isPresent()) {
                int matchedLength = match.get().sourceTerm().length();
                result.add(new Segment.Matched(input.substring(index, index + matchedLength), match.get()));
                index += matchedLength;
            } else {
                // サロゲートペアを分断しないよう、コードポイント単位で進める
                boolean japaneseRun = Characters.isJapanese(input.codePointAt(index));
                int start = index;
                index += Character.charCount(input.codePointAt(index));
                while (index < length
                        && Characters.isJapanese(input.codePointAt(index)) == japaneseRun
                        && dictionary.longestMatch(input, index).isEmpty()) {
                    index += Character.charCount(input.codePointAt(index));
                }
                String text = input.substring(start, index);
                result.add(japaneseRun ? new Segment.Japanese(text) : new Segment.Other(text));
            }
        }
        return result;
    }
}
