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
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link ConvertFormController}の変換ロジック({@code convertAll}/{@code resolveDelimiter})を、
 * Springコンテキストを起動せずに直接検証する例示ベーステスト。
 */
class ConvertFormControllerLogicTest {

    private static ConvertFormController controller() {
        DictionarySource source = () -> List.of(new DictionaryEntry("顧客", "customer"));
        return new ConvertFormController(new PhysicalNameConverter(List.of(source)));
    }

    @Test
    void emptyDelimiterResolvesToTab() {
        assertEquals("\t", controller().resolveDelimiter(""));
    }

    @Test
    void nullDelimiterResolvesToTab() {
        assertEquals("\t", controller().resolveDelimiter(null));
    }

    @Test
    void nonEmptyDelimiterIsKeptAsIs() {
        assertEquals(",", controller().resolveDelimiter(","));
    }

    @Test
    void convertsMultipleLinesJoinedByLineSeparator() {
        String result = controller().convertAll("顧客\n検索", ",", CaseStyle.LOWER_CAMEL_CASE);
        assertEquals("顧客,customer" + System.lineSeparator() + "検索,kensaku", result);
    }

    @Test
    void acceptsAnyLineTerminatorAndIgnoresTrailingOne() {
        // CLI(BufferedReader#readLine)と同じく、末尾の改行の後ろには空行があるとはみなさない
        String result = controller().convertAll("顧客\r\n\r検索\n", ",", CaseStyle.LOWER_CAMEL_CASE);
        String sep = System.lineSeparator();
        assertEquals("顧客,customer" + sep + "," + sep + "検索,kensaku", result);
    }
}
