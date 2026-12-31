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

import cherry.pnamegen.core.PhysicalNameConversionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static cherry.pnamegen.mcp.McpTestClient.objects;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link ReloadDictionaryTool}と、辞書を保持する{@link DictionaryStore}の検証。
 */
class ReloadDictionaryToolTest {

    private Path first;
    private Path second;
    private DictionaryStore dictionaries;
    private ReloadDictionaryTool tool;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws Exception {
        first = Files.writeString(tempDir.resolve("first.properties"), "顧客=customer\n");
        second = Files.writeString(tempDir.resolve("second.csv"), "顧客,client\n名,name\n");
        dictionaries = new DictionaryStore(List.of(first, second));
        tool = new ReloadDictionaryTool(dictionaries);
    }

    private Map<String, Object> reload() {
        return tool.call(new ToolArguments(Map.of()));
    }

    private Object convert(String name) {
        return objects(new ConvertNamesTool(dictionaries).call(new ToolArguments(Map.of("names", List.of(name)))),
                "results").getFirst().get("output");
    }

    private Object totalMatches(String term) {
        return objects(new LookupTermsTool(dictionaries).call(new ToolArguments(Map.of("terms", List.of(term)))),
                "results").getFirst().get("totalMatches");
    }

    @Test
    void editedFileIsReflectedInConversionAndLookupOnlyAfterReload() throws Exception {
        Files.writeString(first, "顧客=customer\n解約=cancellation\n");
        assertEquals("kaiyaku", convert("解約"));
        assertEquals(0, totalMatches("解約"));

        reload();

        assertEquals("cancellation", convert("解約"));
        assertEquals(1, totalMatches("解約"));
    }

    @Test
    void reportsEntryCountsBeforeAndAfterForEachDictionaryInPriorityOrder() throws Exception {
        Files.writeString(first, "顧客=customer\n解約=cancellation\n区切り文字のない行\n");

        assertEquals(List.of(
                        Map.of("path", first.toString(), "entryCount", 2, "previousEntryCount", 1),
                        Map.of("path", second.toString(), "entryCount", 2, "previousEntryCount", 2)),
                reload().get("dictionaries"));
        assertEquals("customerName", convert("顧客名"));
    }

    @Test
    void missingFileIsReportedAndPreviousDictionaryIsKept() throws Exception {
        Files.writeString(first, "顧客=buyer\n");
        Files.delete(second);

        PhysicalNameConversionException e = assertThrows(PhysicalNameConversionException.class, this::reload);

        assertEquals("辞書の再読み込みに失敗しました。以前の辞書を引き続き使用します: "
                + "辞書ファイル(CSV形式)の読み込みに失敗しました: " + second
                + " (原因: NoSuchFileException: " + second + ")", e.getMessage());
        assertEquals("customerName", convert("顧客名"));
        assertEquals(2, totalMatches("顧客"));
    }

    @Test
    void fileInAnotherEncodingIsReportedWithTheLineNumber() throws Exception {
        Files.writeString(first, "# ok\n顧客=customer\n", Charset.forName("windows-31j"));

        PhysicalNameConversionException e = assertThrows(PhysicalNameConversionException.class, this::reload);

        assertEquals("辞書の再読み込みに失敗しました。以前の辞書を引き続き使用します: "
                + "辞書ファイル(プロパティ形式)にUTF-8として解釈できないバイト列があります(2行目)。"
                + "文字コードをUTF-8にしてください: " + first, e.getMessage());
        assertEquals("customer", convert("顧客"));
    }

    @Test
    void returnsNoDictionariesWhenNoneIsGiven() {
        tool = new ReloadDictionaryTool(new DictionaryStore(List.of()));

        assertEquals(List.of(), reload().get("dictionaries"));
    }
}
