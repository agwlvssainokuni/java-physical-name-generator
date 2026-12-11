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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommandLineAliasesTest {

    @Test
    void rewritesDictionaryOptionWithEqualsSign() {
        assertArrayEquals(new String[]{"--pnamegen.dictionary=a.properties"},
                CommandLineAliases.apply(new String[]{"--dictionary=a.properties"}));
    }

    @Test
    void rewritesDictionaryOptionFollowedBySeparateValue() {
        assertArrayEquals(new String[]{"--pnamegen.dictionary=a.properties"},
                CommandLineAliases.apply(new String[]{"--dictionary", "a.properties"}));
    }

    @Test
    void rewritesEveryOccurrenceKeepingOrderAndCommaSeparatedValues() {
        assertArrayEquals(
                new String[]{"--pnamegen.dictionary=a.properties", "--pnamegen.dictionary=b.csv,c.tsv"},
                CommandLineAliases.apply(new String[]{"--dictionary=a.properties", "--dictionary", "b.csv,c.tsv"}));
    }

    @Test
    void leavesOtherArgumentsUntouchedInTheirOrder() {
        assertArrayEquals(
                new String[]{"--server.port=9090", "--pnamegen.dictionary=a.properties", "--dictionary-files=x",
                        "--pnamegen.dictionary=b.csv", "plain"},
                CommandLineAliases.apply(new String[]{"--server.port=9090", "--dictionary=a.properties",
                        "--dictionary-files=x", "--pnamegen.dictionary=b.csv", "plain"}));
    }

    @Test
    void returnsEmptyArrayForNoArguments() {
        assertArrayEquals(new String[0], CommandLineAliases.apply(new String[0]));
    }

    @Test
    void rejectsDictionaryOptionWithoutValue() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CommandLineAliases.apply(new String[]{"--server.port=9090", "--dictionary"}));
        assertEquals("--dictionaryに辞書ファイルを指定してください", e.getMessage());
    }
}
