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

import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.json.TypeRef;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static cherry.pnamegen.mcp.McpTestClient.object;
import static cherry.pnamegen.mcp.McpTestClient.objects;
import static cherry.pnamegen.mcp.McpTestClient.text;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * クライアントとの間で実際にJSON-RPCのメッセージをやり取りして検証する(同じJVMの中でパイプにより接続する)。
 */
@Timeout(60)
class PnamegenMcpServerTest {

    private Path dictionary;
    private McpTestClient client;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws Exception {
        dictionary = Files.writeString(tempDir.resolve("basic.properties"), "顧客=customer\n名=name\n");
        client = connect(List.of(dictionary));
    }

    @AfterEach
    void tearDown() throws Exception {
        client.close();
    }

    private static McpTestClient connect(List<Path> dictionaries) throws Exception {
        PipedOutputStream toServer = new PipedOutputStream();
        PipedInputStream serverInput = new PipedInputStream(toServer);
        PipedInputStream fromServer = new PipedInputStream();
        PipedOutputStream serverOutput = new PipedOutputStream(fromServer);
        PnamegenMcpServer.start(
                new StdioServerTransportProvider(McpJsonDefaults.getMapper(), serverInput, serverOutput),
                new DictionaryStore(dictionaries));
        return new McpTestClient(fromServer, toServer);
    }

    @Test
    void initializeShowsServerInfoAndHowToUseTheServer() throws Exception {
        Map<String, Object> result = client.initialize();

        assertEquals("2025-11-25", result.get("protocolVersion"));
        assertEquals(Map.of("name", "pnamegen", "version", VersionProvider.version()), result.get("serverInfo"));
        assertEquals(Map.of("listChanged", false), object(result, "capabilities").get("tools"));
        String instructions = (String) result.get("instructions");
        for (String tool : List.of("convert_names", "lookup_terms", "reload_dictionary")) {
            assertTrue(instructions.contains(tool), instructions);
        }
        assertTrue(instructions.endsWith("辞書ファイル(先のものほど優先):\n- " + dictionary.toAbsolutePath()),
                instructions);
    }

    @Test
    void instructionsShowAbsolutePathsOfDictionariesInPriorityOrder() {
        String instructions = PnamegenMcpServer.instructions(List.of(Path.of("b/../b.csv"), Path.of("a.tsv")));

        assertTrue(instructions.endsWith("\n- " + Path.of("b.csv").toAbsolutePath()
                + "\n- " + Path.of("a.tsv").toAbsolutePath()), instructions);
    }

    @Test
    void instructionsTellWhenNoDictionaryIsGiven() {
        String instructions = PnamegenMcpServer.instructions(List.of());

        assertTrue(instructions.endsWith("辞書ファイル(先のものほど優先): なし(すべての日本語をローマ字で変換する)"),
                instructions);
    }

    @Test
    void listsToolsWithSchemasAndAnnotations() throws Exception {
        client.initialize();

        List<Map<String, Object>> tools = objects(object(client.request("tools/list", Map.of()), "result"), "tools");

        assertEquals(List.of("convert_names", "lookup_terms", "reload_dictionary"),
                tools.stream().map(tool -> tool.get("name")).toList());
        for (Map<String, Object> tool : tools) {
            assertNotNull(tool.get("description"));
            assertEquals("object", object(tool, "inputSchema").get("type"));
            assertEquals("object", object(tool, "outputSchema").get("type"));
        }
        assertEquals(List.of(true, true, false),
                tools.stream().map(tool -> object(tool, "annotations").get("readOnlyHint")).toList());
    }

    static Stream<Arguments> validCalls() {
        return Stream.of(
                Arguments.of("convert_names", Map.of("names", List.of("顧客名"))),
                Arguments.of("convert_names", Map.of("names", List.of("解約ID", ""), "includeParts", true)),
                Arguments.of("convert_names", Map.of("names", Collections.nCopies(200, "名"))),
                Arguments.of("convert_names", Map.of("names", List.of("名".repeat(1000)))),
                Arguments.of("lookup_terms", Map.of("terms", List.of("顧客", "none"))),
                Arguments.of("lookup_terms", Map.of("terms", Collections.nCopies(100, "名"), "limit", 100)),
                Arguments.of("lookup_terms", Map.of("terms", List.of("名"), "limit", 1.0)),
                Arguments.of("reload_dictionary", Map.of()));
    }

    /** 結果が出力スキーマに適合しない場合、MCP SDKはエラーを返す。 */
    @ParameterizedTest
    @MethodSource("validCalls")
    void resultConformsToTheOutputSchemaAndIsAlsoGivenAsText(String tool, Map<String, Object> arguments)
            throws Exception {
        client.initialize();

        Map<String, Object> result = client.callTool(tool, arguments);

        assertEquals(false, result.get("isError"), result::toString);
        assertNotNull(result.get("structuredContent"));
        assertEquals(result.get("structuredContent"),
                McpJsonDefaults.getMapper().readValue(text(result), new TypeRef<Map<String, Object>>() {
                }));
    }

    @Test
    void toolCanBeCalledWithoutArguments() throws Exception {
        client.initialize();

        Map<String, Object> response = client.request("tools/call", Map.of("name", "reload_dictionary"));

        assertEquals(1, objects(object(object(response, "result"), "structuredContent"), "dictionaries").size());
    }

    static Stream<Arguments> invalidCalls() {
        return Stream.of(
                Arguments.of("convert_names", Map.of(), "names"),
                Arguments.of("convert_names", Map.of("names", List.of()), "names"),
                Arguments.of("convert_names", Map.of("names", "顧客名"), "names"),
                Arguments.of("convert_names", Map.of("names", Collections.nCopies(201, "名")), "names"),
                Arguments.of("convert_names", Map.of("names", List.of("名".repeat(1001))), "names/0"),
                Arguments.of("convert_names", Map.of("names", List.of("名"), "caseStyle", "Snake_Case"), "caseStyle"),
                Arguments.of("convert_names", Map.of("names", List.of("名"), "case", "snake_case"), "case"),
                Arguments.of("lookup_terms", Map.of("terms", List.of("")), "terms/0"),
                Arguments.of("lookup_terms", Map.of("terms", Collections.nCopies(101, "名")), "terms"),
                Arguments.of("lookup_terms", Map.of("terms", List.of("名"), "limit", 0), "limit"),
                Arguments.of("lookup_terms", Map.of("terms", List.of("名"), "limit", 101), "limit"),
                Arguments.of("reload_dictionary", Map.of("path", "x.csv"), "path"));
    }

    @ParameterizedTest
    @MethodSource("invalidCalls")
    void invalidArgumentsAreReportedAsToolError(String tool, Map<String, Object> arguments, String cause)
            throws Exception {
        client.initialize();

        Map<String, Object> result = client.callTool(tool, arguments);

        assertEquals(true, result.get("isError"));
        assertTrue(text(result).contains(cause), () -> text(result));
        assertFalse(result.containsKey("structuredContent"));
    }

    @Test
    void failureOfReloadIsReportedAsToolErrorAndTheServerContinues() throws Exception {
        client.initialize();
        Files.delete(dictionary);

        Map<String, Object> result = client.callTool("reload_dictionary", Map.of());

        assertEquals(true, result.get("isError"));
        assertTrue(text(result).startsWith("辞書の再読み込みに失敗しました。以前の辞書を引き続き使用します: "),
                () -> text(result));
        Map<String, Object> converted = client.callTool("convert_names", Map.of("names", List.of("顧客名")));
        assertEquals("customerName",
                objects(object(converted, "structuredContent"), "results").getFirst().get("output"));
    }

    @Test
    void unknownToolIsReportedAsProtocolError() throws Exception {
        client.initialize();

        Map<String, Object> response = client.request("tools/call", Map.of("name", "none", "arguments", Map.of()));

        assertEquals(-32602, object(response, "error").get("code"));
    }

    /**
     * 新旧両方のプロトコルに対応するクライアントは、最初に{@code server/discover}(2026-07-28版以降)を送り、
     * 未対応を示すエラーが返ると{@code initialize}に切り替える。
     */
    @Test
    void clientCanFallBackToInitializeAfterDiscoverIsRejected() throws Exception {
        Map<String, Object> response = client.request("server/discover", Map.of("_meta", Map.of(
                "io.modelcontextprotocol/protocolVersion", "2026-07-28",
                "io.modelcontextprotocol/clientCapabilities", Map.of())));

        assertEquals(-32601, object(response, "error").get("code"));
        assertEquals("2025-11-25", client.initialize().get("protocolVersion"));
    }
}
