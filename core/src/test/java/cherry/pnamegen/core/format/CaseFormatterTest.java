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

package cherry.pnamegen.core.format;

import cherry.pnamegen.core.CaseStyle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CaseFormatterTest {

    private final CaseFormatter formatter = new CaseFormatter();
    private final List<String> words = List.of("customer", "name");

    @Test
    void formatsLowerCamelCase() {
        assertEquals("customerName", formatter.format(words, CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void formatsUpperCamelCase() {
        assertEquals("CustomerName", formatter.format(words, CaseStyle.UPPER_CAMEL_CASE));
    }

    @Test
    void formatsSnakeCase() {
        assertEquals("customer_name", formatter.format(words, CaseStyle.SNAKE_CASE));
    }

    @Test
    void formatsScreamingSnakeCase() {
        assertEquals("CUSTOMER_NAME", formatter.format(words, CaseStyle.SCREAMING_SNAKE_CASE));
    }

    @Test
    void formatsKebabCase() {
        assertEquals("customer-name", formatter.format(words, CaseStyle.KEBAB_CASE));
    }

    @Test
    void formatsScreamingKebabCase() {
        assertEquals("CUSTOMER-NAME", formatter.format(words, CaseStyle.SCREAMING_KEBAB_CASE));
    }

    @Test
    void returnsEmptyStringForEmptyWordList() {
        assertEquals("", formatter.format(List.of(), CaseStyle.LOWER_CAMEL_CASE));
    }

    @ParameterizedTest
    @EnumSource(CaseStyle.class)
    void returnsEmptyStringForEmptyWordListInEveryStyle(CaseStyle style) {
        assertEquals("", formatter.format(List.of(), style));
    }

    @ParameterizedTest
    @CsvSource({
            "LOWER_CAMEL_CASE, customerId",
            "UPPER_CAMEL_CASE, CustomerId",
            "SNAKE_CASE, customer_id",
            "SCREAMING_SNAKE_CASE, CUSTOMER_ID",
            "KEBAB_CASE, customer-id",
            "SCREAMING_KEBAB_CASE, CUSTOMER-ID",
    })
    void lowerCasesWordsContainingUpperCaseBeforeFormatting(CaseStyle style, String expected) {
        // 各単語を小文字にしてから整形するため、"ID"のような大文字の単語もケーススタイルに従う
        assertEquals(expected, formatter.format(List.of("customer", "ID"), style));
    }

    @ParameterizedTest
    @CsvSource({
            "LOWER_CAMEL_CASE, order2Item",
            "UPPER_CAMEL_CASE, Order2Item",
            "SNAKE_CASE, order_2_item",
            "SCREAMING_SNAKE_CASE, ORDER_2_ITEM",
            "KEBAB_CASE, order-2-item",
            "SCREAMING_KEBAB_CASE, ORDER-2-ITEM",
    })
    void keepsDigitWordsAsIs(CaseStyle style, String expected) {
        assertEquals(expected, formatter.format(List.of("order", "2", "item"), style));
    }
}
