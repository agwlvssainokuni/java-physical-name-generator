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

package cherry.pnamegen.core;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PhysicalNameConverterPropertyTest {

    private final PhysicalNameConverter converter = new PhysicalNameConverter(List.of());

    /**
     * ひらがな・カタカナ(小書き・半角を含む)・漢字(拡張領域・互換漢字・踊り字を含む)のみからなる論理名。
     */
    @Provide
    Arbitrary<String> japaneseOnlyLogicalName() {
        Arbitrary<String> chars = Arbitraries.of(
                "あ", "き", "ゃ", "っ", "ん", "ゔ",
                "ア", "キ", "ャ", "ッ", "ン", "ヴ", "ァ", "ィ", "ゥ", "ェ", "ォ", "ヮ", "ヵ", "ヶ", "ー", "・",
                "ｱ", "ｷ", "ｬ", "ｯ", "ﾝ", "ｰ", "ﾞ", "ﾟ",
                "顧", "客", "名", "検", "索", "々", "〆", "〇", "㐂", "𠮷", "﨑");
        return chars.list().ofMinSize(1).ofMaxSize(8).map(parts -> String.join("", parts));
    }

    /**
     * 日本語・英数字(全角・半角)・空白・記号が混在する論理名。
     */
    @Provide
    Arbitrary<String> mixedLogicalName() {
        Arbitrary<String> japanese = japaneseOnlyLogicalName();
        Arbitrary<String> alphanumeric = Arbitraries.strings()
                .withChars("abcXYZ019ＡＢ１éÜßÆøŁαΔΩϑµМоскваЪь한국ﬁ").ofMinLength(1).ofMaxLength(4);
        Arbitrary<String> separator = Arbitraries.strings()
                .withChars(" 　-_./()（）・、!+&#").ofMinLength(1).ofMaxLength(2);
        return Arbitraries.oneOf(japanese, alphanumeric, separator).list().ofMinSize(1).ofMaxSize(6)
                .map(parts -> String.join("", parts));
    }

    @Property
    void mixedInputProducesAsciiIdentifierWithoutSymbols(@ForAll("mixedLogicalName") String logicalName) {
        String physicalName = converter.convert(logicalName, CaseStyle.SNAKE_CASE);
        assertTrue(physicalName.matches("[a-z0-9]*(_[a-z0-9]+)*"),
                () -> logicalName + " -> " + physicalName);
    }

    @Property
    void japaneseOnlyInputProducesAsciiIdentifier(@ForAll("japaneseOnlyLogicalName") String logicalName) {
        String physicalName = converter.convert(logicalName, CaseStyle.SNAKE_CASE);
        assertTrue(physicalName.matches("[a-z]*(_[a-z]+)*"),
                () -> logicalName + " -> " + physicalName);
    }
}
