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

package cherry.pnamegen.web;

import cherry.pnamegen.core.CaseStyle;
import cherry.pnamegen.core.PhysicalNameConverter;
import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionarySource;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 出力行が「元の行+区切り文字+物理名」の形式になるという不変条件を検証する(BR-web-6、NFR設計での限定PBT適用)。
 */
class ConvertFormControllerPropertyTest {

    private static PhysicalNameConverter converter() {
        DictionarySource source = () -> List.of(new DictionaryEntry("顧客", "customer", 0));
        return new PhysicalNameConverter(List.of(source));
    }

    private final ConvertFormController controller = new ConvertFormController(converter());

    @Provide
    Arbitrary<String> singleLineLogicalName() {
        return Arbitraries.strings().withChars("顧客名検索abcABC123").ofMinLength(1).ofMaxLength(10);
    }

    @Provide
    Arbitrary<String> delimiter() {
        return Arbitraries.of(",", "\t", ";", "|");
    }

    @Property
    void outputLineIsOriginalPlusDelimiterPlusPhysicalName(
            @ForAll("singleLineLogicalName") String logicalName,
            @ForAll("delimiter") String delimiter) {
        String result = controller.convertAll(logicalName, delimiter, CaseStyle.LOWER_CAMEL_CASE);
        String expectedPhysicalName = converter().convert(logicalName, CaseStyle.LOWER_CAMEL_CASE);
        assertEquals(logicalName + delimiter + expectedPhysicalName, result);
    }
}
