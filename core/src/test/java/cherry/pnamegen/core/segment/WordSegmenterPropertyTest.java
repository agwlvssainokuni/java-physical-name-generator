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
import cherry.pnamegen.core.text.Characters;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WordSegmenterPropertyTest {

    private final WordSegmenter segmenter = new WordSegmenter(new DictionaryHolder(List.of(fixedDictionary())));

    private static DictionarySource fixedDictionary() {
        return () -> List.of(
                new DictionaryEntry("顧客", "customer"),
                new DictionaryEntry("名", "name"),
                new DictionaryEntry("ID", "ID"));
    }

    /**
     * 日本語・英数字(全角・アクセント付き・ギリシャ文字を含む)・区切り文字(空白・記号・中黒)が混在する文字列。
     */
    @Provide
    Arbitrary<String> mixedText() {
        Arbitrary<String> kanjiHiraganaKatakana = Arbitraries.strings()
                .withChars("顧客名検索機能さとうカタカナー々𠮷")
                .ofMinLength(0).ofMaxLength(4);
        Arbitrary<String> alphanumeric = Arbitraries.strings()
                .withChars("ABCIDxyz019ＡＩＤ１éαΔ")
                .ofMinLength(0).ofMaxLength(4);
        Arbitrary<String> separators = Arbitraries.strings()
                .withChars(" 　-_./()（）・、!+#")
                .ofMinLength(0).ofMaxLength(2);
        return Arbitraries.oneOf(kanjiHiraganaKatakana, alphanumeric, separators).list().ofMinSize(1).ofMaxSize(6)
                .map(parts -> String.join("", parts));
    }

    /**
     * 分割結果を連結すると、入力から区切り文字を除いたものに一致する(区切り文字以外の文字は失われず、順序も変わらない)。
     * 辞書の見出し語は区切り文字を含まないため、区切り文字はすべて除去される。
     */
    @Property
    void concatenationOfSegmentTextsEqualsInputWithoutSeparators(@ForAll("mixedText") String input) {
        List<Segment> segments = segmenter.segment(input);
        StringBuilder rebuilt = new StringBuilder();
        segments.forEach(s -> rebuilt.append(s.text()));
        StringBuilder expected = new StringBuilder();
        input.codePoints().filter(c -> !Characters.isWordSeparator(c)).forEach(expected::appendCodePoint);
        assertEquals(expected.toString(), rebuilt.toString());
    }

    /**
     * 辞書にヒットしない部分は、日本語の部分は日本語の文字のみ、英数字の部分は日本語以外の英数字のみからなる。
     */
    @Property
    void unmatchedSegmentsConsistOfASingleCharacterClass(@ForAll("mixedText") String input) {
        for (Segment segment : segmenter.segment(input)) {
            switch (segment) {
                case Segment.Japanese japanese -> assertTrue(
                        japanese.text().codePoints().allMatch(Characters::isJapanese), japanese.toString());
                case Segment.Other other -> assertTrue(other.text().codePoints().allMatch(
                        c -> !Characters.isJapanese(c) && !Characters.isWordSeparator(c)), other.toString());
                case Segment.Matched matched -> {
                    // 辞書にヒットした部分は、見出し語と同じ長さの元の表記
                    assertEquals(matched.entry().sourceTerm().length(), matched.text().length(), matched.toString());
                }
            }
        }
    }

    @Property
    void noSegmentHasEmptyText(@ForAll("mixedText") String input) {
        List<Segment> segments = segmenter.segment(input);
        segments.forEach(s -> assertFalse(s.text().isEmpty()));
    }
}
