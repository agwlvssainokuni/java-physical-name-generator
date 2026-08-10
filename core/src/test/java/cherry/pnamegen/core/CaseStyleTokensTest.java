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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaseStyleTokensTest {

    @Test
    void resolvesAllSixTokens() {
        assertEquals(Optional.of(CaseStyle.LOWER_CAMEL_CASE), CaseStyleTokens.resolve("camelCase"));
        assertEquals(Optional.of(CaseStyle.UPPER_CAMEL_CASE), CaseStyleTokens.resolve("CamelCase"));
        assertEquals(Optional.of(CaseStyle.SNAKE_CASE), CaseStyleTokens.resolve("snake_case"));
        assertEquals(Optional.of(CaseStyle.SCREAMING_SNAKE_CASE), CaseStyleTokens.resolve("SNAKE_CASE"));
        assertEquals(Optional.of(CaseStyle.KEBAB_CASE), CaseStyleTokens.resolve("kebab-case"));
        assertEquals(Optional.of(CaseStyle.SCREAMING_KEBAB_CASE), CaseStyleTokens.resolve("KEBAB-CASE"));
    }

    @Test
    void returnsEmptyForUnknownToken() {
        assertTrue(CaseStyleTokens.resolve("not-a-case").isEmpty());
    }
}
