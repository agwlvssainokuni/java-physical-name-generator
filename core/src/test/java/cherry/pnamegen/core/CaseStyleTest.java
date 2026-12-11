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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaseStyleTest {

    @ParameterizedTest
    @CsvSource({
            "camelCase, LOWER_CAMEL_CASE",
            "CamelCase, UPPER_CAMEL_CASE",
            "snake_case, SNAKE_CASE",
            "SNAKE_CASE, SCREAMING_SNAKE_CASE",
            "kebab-case, KEBAB_CASE",
            "KEBAB-CASE, SCREAMING_KEBAB_CASE",
    })
    void resolvesAllSixTokens(String token, CaseStyle expected) {
        assertEquals(Optional.of(expected), CaseStyle.fromToken(token));
    }

    @ParameterizedTest
    @EnumSource(CaseStyle.class)
    void tokenRoundTripsThroughFromToken(CaseStyle style) {
        assertEquals(Optional.of(style), CaseStyle.fromToken(style.token()));
    }

    @Test
    void returnsEmptyForUnknownToken() {
        assertTrue(CaseStyle.fromToken("not-a-case").isEmpty());
        // 大文字小文字は区別する(enum定数名では解決しない)
        assertTrue(CaseStyle.fromToken("CAMELCASE").isEmpty());
        assertTrue(CaseStyle.fromToken("LOWER_CAMEL_CASE").isEmpty());
    }

    @Test
    void returnsEmptyForTokenWithSurroundingSpacesOrEmptyToken() {
        // 前後の空白は除去せず、そのまま比較する
        assertTrue(CaseStyle.fromToken(" camelCase").isEmpty());
        assertTrue(CaseStyle.fromToken("camelCase ").isEmpty());
        assertTrue(CaseStyle.fromToken("").isEmpty());
    }
}
