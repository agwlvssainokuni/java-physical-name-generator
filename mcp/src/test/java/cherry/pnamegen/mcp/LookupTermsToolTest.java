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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static cherry.pnamegen.mcp.McpTestClient.objects;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LookupTermsToolTest {

    private Path finance;
    private Path common;
    private LookupTermsTool tool;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws Exception {
        finance = Files.writeString(tempDir.resolve("finance.properties"), """
                中途解約=early cancellation
                解約=cancellation
                口座=account
                """);
        common = Files.writeString(tempDir.resolve("common.csv"), """
                解約,termination
                口座,account
                郵便番号,postal code
                メール,email
                区分,type
                """);
        tool = new LookupTermsTool(new DictionaryStore(List.of(finance, common)));
    }

    private List<Map<String, Object>> results(Map<String, Object> arguments) {
        return objects(tool.call(new ToolArguments(arguments)), "results");
    }

    private Map<String, Object> lookup(String term) {
        return results(Map.of("terms", List.of(term))).getFirst();
    }

    private static List<String> targets(Map<String, Object> result) {
        return objects(result, "matches").stream().map(match -> (String) match.get("targetTerm")).toList();
    }

    private static Map<String, Object> match(String source, String target, Path dictionary, boolean exact,
                                             boolean usedInConversion) {
        return Map.of("sourceTerm", source, "targetTerm", target, "dictionary", dictionary.toString(),
                "exact", exact, "usedInConversion", usedInConversion);
    }

    @Test
    void findsAllTranslationsOfATermAcrossDictionariesAndShowsWhichOneIsUsed() {
        Map<String, Object> result = lookup("解約");

        assertEquals("解約", result.get("term"));
        assertEquals(3, result.get("totalMatches"));
        assertEquals(List.of(
                match("解約", "cancellation", finance, true, true),
                match("解約", "termination", common, true, false),
                match("中途解約", "early cancellation", finance, false, true)), result.get("matches"));
    }

    @Test
    void findsJapaneseTermsFromAnEnglishWord() {
        assertEquals(List.of(
                match("解約", "cancellation", finance, true, true),
                match("中途解約", "early cancellation", finance, false, true)), lookup("cancellation").get("matches"));
    }

    @Test
    void sameTranslationInSeveralDictionariesIsShownAsUsedForEach() {
        assertEquals(List.of(
                match("口座", "account", finance, true, true),
                match("口座", "account", common, true, true)), lookup("口座").get("matches"));
    }

    @ParameterizedTest
    @CsvSource({
            "postal code, postal code",
            "postal_code, postal code",
            "POSTAL-CODE, postal code",
            "ｐｏｓｔａｌ　ｃｏｄｅ, postal code",
            "' postal  code ', postal code",
            "ﾒｰﾙ, email"})
    void ignoresDifferencesInCaseWidthAndSeparators(String term, String expected) {
        Map<String, Object> result = lookup(term);

        assertEquals(List.of(expected), targets(result));
        assertEquals(true, objects(result, "matches").getFirst().get("exact"));
    }

    @Test
    void ordersExactMatchesFirstThenShorterOnes(@TempDir Path tempDir) throws Exception {
        Path dictionary = Files.writeString(tempDir.resolve("order.properties"), """
                利用者氏名=user full name
                ファイル名=file name
                名=name
                別名=alias name
                """);
        tool = new LookupTermsTool(new DictionaryStore(List.of(dictionary)));

        assertEquals(List.of("name", "file name", "alias name", "user full name"), targets(lookup("name")));
    }

    @Test
    void limitsTheNumberOfMatchesPerTermAndReportsTheTotal(@TempDir Path tempDir) throws Exception {
        Path dictionary = Files.writeString(tempDir.resolve("many.properties"), IntStream.range(0, 25)
                .mapToObj(i -> "項目" + (char) ('あ' + i) + "=item " + (char) ('a' + i) + "\n")
                .collect(Collectors.joining()));
        tool = new LookupTermsTool(new DictionaryStore(List.of(dictionary)));

        Map<String, Object> byDefault = lookup("項目");
        assertEquals(25, byDefault.get("totalMatches"));
        assertEquals(20, objects(byDefault, "matches").size());

        Map<String, Object> limited = results(Map.of("terms", List.of("項目"), "limit", 3)).getFirst();
        assertEquals(25, limited.get("totalMatches"));
        assertEquals(List.of("item a", "item b", "item c"), targets(limited));
    }

    @ParameterizedTest
    @CsvSource({"該当なし", "' '", "'　'", "_"})
    void returnsNoMatchesForAnUnknownOrBlankTerm(String term) {
        Map<String, Object> result = lookup(term);

        assertEquals(term, result.get("term"));
        assertEquals(0, result.get("totalMatches"));
        assertEquals(List.of(), result.get("matches"));
    }

    @Test
    void returnsResultsInTheOrderOfTerms() {
        assertEquals(List.of("区分", "解約", "区分"),
                results(Map.of("terms", List.of("区分", "解約", "区分"))).stream()
                        .map(result -> result.get("term")).toList());
    }
}
