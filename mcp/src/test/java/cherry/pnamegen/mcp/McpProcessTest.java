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
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static cherry.pnamegen.mcp.McpTestClient.object;
import static cherry.pnamegen.mcp.McpTestClient.objects;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * サーバを別プロセスとして起動し、標準入出力での通信・環境変数・終了コードを含めて検証する
 * (標準入力・環境変数はテストを実行しているJVMの中では差し替えられないため)。
 */
@Timeout(120)
class McpProcessTest {

    @TempDir
    private Path tempDir;
    private Path client;
    private Path customer;

    @BeforeEach
    void setUp() throws IOException {
        client = Files.writeString(tempDir.resolve("client.properties"), "顧客=client\n");
        customer = Files.writeString(tempDir.resolve("customer.csv"), "顧客,customer\n名,name\n");
    }

    private static Process start(Map<String, String> env, List<String> jvmOptions, String... args)
            throws IOException {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.addAll(jvmOptions);
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(PnamegenMcpApplication.class.getName());
        command.addAll(List.of(args));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.environment().remove(McpServerCommand.DEFAULT_DICTIONARY_ENV);
        builder.environment().putAll(env);
        return builder.start();
    }

    /** サーバを起動して「顧客名」を変換し、結果を返す。サーバが正常に終了し、余分な出力がないことも確認する。 */
    private static Object convertCustomerName(Map<String, String> env, List<String> jvmOptions, String... args)
            throws Exception {
        Process process = start(env, jvmOptions, args);
        try {
            McpTestClient mcp = new McpTestClient(process.getInputStream(), process.getOutputStream());
            mcp.initialize();
            Map<String, Object> result = mcp.callTool("convert_names", Map.of("names", List.of("顧客名")));
            mcp.close();

            assertEquals("", mcp.remainingOutput());
            assertEquals("", new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8));
            assertTrue(process.waitFor(30, TimeUnit.SECONDS), "標準入力を閉じてもサーバが終了しない");
            assertEquals(0, process.exitValue());
            return objects(object(result, "structuredContent"), "results").getFirst().get("output");
        } finally {
            process.destroyForcibly();
        }
    }

    @Test
    void servesOverStandardInputAndOutputUntilInputIsClosed() throws Exception {
        assertEquals("kokyakumei", convertCustomerName(Map.of(), List.of()));
    }

    @Test
    void dictionaryOptionAcceptsRepetitionAndCommasAndIgnoresBlanks() throws Exception {
        assertEquals("clientName", convertCustomerName(Map.of(), List.of(),
                "--dictionary", " " + client + " , ,", "--dictionary", customer.toString()));
    }

    @Test
    void dictionaryCanBeGivenByEnvironmentVariable() throws Exception {
        assertEquals("customerName", convertCustomerName(
                Map.of(McpServerCommand.DEFAULT_DICTIONARY_ENV, customer + "," + client), List.of()));
    }

    @Test
    void dictionarySystemPropertyTakesPrecedenceOverEnvironmentVariable() throws Exception {
        assertEquals("customerName", convertCustomerName(
                Map.of(McpServerCommand.DEFAULT_DICTIONARY_ENV, client.toString()),
                List.of("-D" + McpServerCommand.DEFAULT_DICTIONARY_PROPERTY + "=" + customer)));
    }

    @Test
    void dictionaryOptionTakesPrecedenceOverSystemPropertyAndEnvironmentVariable() throws Exception {
        assertEquals("customerName", convertCustomerName(
                Map.of(McpServerCommand.DEFAULT_DICTIONARY_ENV, client.toString()),
                List.of("-D" + McpServerCommand.DEFAULT_DICTIONARY_PROPERTY + "=" + client),
                "--dictionary", customer.toString()));
    }

    private static void assertFailsToStart(String expectedError, String dictionary) throws Exception {
        Process process = start(Map.of(), List.of(), "--dictionary", dictionary);
        try {
            String stdout = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(process.waitFor(30, TimeUnit.SECONDS));

            assertEquals(1, process.exitValue());
            assertEquals("", stdout);
            assertEquals(expectedError, stderr.strip());
        } finally {
            process.destroyForcibly();
        }
    }

    @Test
    void failsToStartWhenDictionaryDoesNotExist() throws Exception {
        Path missing = tempDir.resolve("missing.csv");

        assertFailsToStart("エラー: 辞書ファイルが見つかりません: " + missing, missing.toString());
    }

    @Test
    void failsToStartWhenDictionaryFormatIsNotSupported() throws Exception {
        Path text = Files.writeString(tempDir.resolve("dictionary.txt"), "顧客=customer\n");

        assertFailsToStart("エラー: サポートされない辞書ファイル形式です(.properties/.csv/.tsvのみ対応): " + text,
                text.toString());
    }

    @Test
    void failsToStartWhenDictionaryCannotBeRead() throws Exception {
        Path shiftJis = Files.writeString(tempDir.resolve("sjis.csv"), "顧客,customer\n", Charset.forName("windows-31j"));

        assertFailsToStart("エラー: 辞書ファイル(CSV形式)にUTF-8として解釈できないバイト列があります(1行目)。"
                + "文字コードをUTF-8にしてください: " + shiftJis, shiftJis.toString());
    }
}
