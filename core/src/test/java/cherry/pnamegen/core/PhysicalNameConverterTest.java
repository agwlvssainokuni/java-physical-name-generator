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

import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionarySource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PhysicalNameConverterTest {

    private static PhysicalNameConverter converterWithSampleDictionary() {
        DictionarySource source = () -> List.of(
                new DictionaryEntry("顧客", "customer", 0),
                new DictionaryEntry("名", "name", 1),
                new DictionaryEntry("注文", "order", 2),
                new DictionaryEntry("日時", "date time", 3),
                new DictionaryEntry("ID", "ID", 4));
        return new PhysicalNameConverter(List.of(source));
    }

    @Test
    void convertsDictionaryMatchedWordsToAllSixCaseStyles() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("customerName", converter.convert("顧客名", CaseStyle.LOWER_CAMEL_CASE));
        assertEquals("CustomerName", converter.convert("顧客名", CaseStyle.UPPER_CAMEL_CASE));
        assertEquals("customer_name", converter.convert("顧客名", CaseStyle.SNAKE_CASE));
        assertEquals("CUSTOMER_NAME", converter.convert("顧客名", CaseStyle.SCREAMING_SNAKE_CASE));
        assertEquals("customer-name", converter.convert("顧客名", CaseStyle.KEBAB_CASE));
        assertEquals("CUSTOMER-NAME", converter.convert("顧客名", CaseStyle.SCREAMING_KEBAB_CASE));
    }

    @Test
    void splitsMultiWordTargetTermAcrossWords() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("orderDateTime", converter.convert("注文日時", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void fallsBackToRomajiForUnknownJapaneseWord() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("kensaku", converter.convert("検索", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void nullInputReturnsNull() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertNull(converter.convert(null, CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void emptyInputReturnsEmptyString() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("", converter.convert("", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void reloadPicksUpChangesFromDictionarySource() {
        java.util.concurrent.atomic.AtomicReference<List<DictionaryEntry>> entries =
                new java.util.concurrent.atomic.AtomicReference<>(List.of());
        DictionarySource source = () -> entries.get();
        PhysicalNameConverter converter = new PhysicalNameConverter(List.of(source));

        assertEquals("kensaku", converter.convert("検索", CaseStyle.LOWER_CAMEL_CASE));

        entries.set(List.of(new DictionaryEntry("検索", "search", 0)));
        converter.reload();

        assertEquals("search", converter.convert("検索", CaseStyle.LOWER_CAMEL_CASE));
    }
}
