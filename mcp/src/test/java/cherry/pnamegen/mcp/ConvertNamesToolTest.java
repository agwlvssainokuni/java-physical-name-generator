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

package cherry.pnamegen.mcp;

import cherry.pnamegen.core.CaseStyle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static cherry.pnamegen.mcp.McpTestClient.objects;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConvertNamesToolTest {

    private ConvertNamesTool tool;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws Exception {
        Path dictionary = Files.writeString(tempDir.resolve("basic.properties"),
                "顧客=customer\n名=name\n時間=time\n予定日=scheduled date\n");
        tool = new ConvertNamesTool(new DictionaryStore(List.of(dictionary)));
    }

    private Map<String, Object> call(Map<String, Object> arguments) {
        return tool.call(new ToolArguments(arguments));
    }

    @Test
    void convertsAllNamesInOrder() {
        Map<String, Object> response = call(Map.of("names", List.of("顧客名", "予定日", "顧客名")));

        assertEquals(List.of("顧客名", "予定日", "顧客名"),
                objects(response, "results").stream().map(result -> result.get("input")).toList());
        assertEquals(List.of("customerName", "scheduledDate", "customerName"),
                objects(response, "results").stream().map(result -> result.get("output")).toList());
    }

    @Test
    void reportsUnregisteredTermsOfEachNameAndOfAllNamesWithoutDuplicates() {
        Map<String, Object> response = call(Map.of("names", List.of("解約予定日", "顧客名", "時間帯", "解約時間")));

        assertEquals(List.of(List.of("解約"), List.of(), List.of("帯"), List.of("解約")),
                objects(response, "results").stream().map(result -> result.get("unregisteredTerms")).toList());
        assertEquals(List.of("解約", "帯"), response.get("unregisteredTerms"));
    }

    @Test
    void caseStyleDefaultsToCamelCase() {
        Map<String, Object> response = call(Map.of("names", List.of("顧客名")));

        assertEquals("camelCase", response.get("caseStyle"));
        assertEquals("customerName", objects(response, "results").getFirst().get("output"));
    }

    @ParameterizedTest
    @CsvSource({
            "camelCase, customerName",
            "CamelCase, CustomerName",
            "snake_case, customer_name",
            "SNAKE_CASE, CUSTOMER_NAME",
            "kebab-case, customer-name",
            "KEBAB-CASE, CUSTOMER-NAME"})
    void convertsToTheSpecifiedCaseStyle(String caseStyle, String expected) {
        Map<String, Object> response = call(Map.of("names", List.of("顧客名"), "caseStyle", caseStyle));

        assertEquals(caseStyle, response.get("caseStyle"));
        assertEquals(expected, objects(response, "results").getFirst().get("output"));
    }

    @Test
    void partsAreOmittedUnlessRequested() {
        assertEquals(List.of("input", "output", "unregisteredTerms"),
                List.copyOf(objects(call(Map.of("names", List.of("顧客名"))), "results").getFirst().keySet()));
        assertEquals(List.of("input", "output", "unregisteredTerms"),
                List.copyOf(objects(call(Map.of("names", List.of("顧客名"), "includeParts", false)), "results")
                        .getFirst().keySet()));
    }

    @Test
    void partsShowWordsAndOriginOfEachPart() {
        Map<String, Object> response = call(Map.of("names", List.of("解約予定日ID"), "includeParts", true));

        assertEquals(List.of(
                        Map.of("text", "解約", "words", List.of("kaiyaku"), "origin", "ROMAJI"),
                        Map.of("text", "予定日", "words", List.of("scheduled", "date"), "origin", "DICTIONARY"),
                        Map.of("text", "ID", "words", List.of("ID"), "origin", "ALPHANUMERIC")),
                objects(response, "results").getFirst().get("parts"));
    }

    @Test
    void nameWithoutWordsIsConvertedToEmptyString() {
        Map<String, Object> response = call(Map.of("names", List.of("", "・"), "includeParts", true));

        for (Map<String, Object> result : objects(response, "results")) {
            assertEquals("", result.get("output"));
            assertEquals(List.of(), result.get("unregisteredTerms"));
            assertEquals(List.of(), result.get("parts"));
        }
        assertEquals(List.of(), response.get("unregisteredTerms"));
    }

    @Test
    void inputSchemaListsAllCaseStyles() {
        Map<String, Object> properties = McpTestClient.object(tool.definition().inputSchema(), "properties");

        assertEquals(List.of(CaseStyle.values()).stream().map(CaseStyle::token).toList(),
                McpTestClient.object(properties, "caseStyle").get("enum"));
        assertTrue(tool.definition().annotations().readOnlyHint());
    }
}
