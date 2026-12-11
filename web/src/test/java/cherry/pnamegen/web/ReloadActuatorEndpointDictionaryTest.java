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

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalManagementPort;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 辞書の再読み込み({@link ReloadActuatorEndpoint})の副作用と失敗時の挙動を、一時ファイルの辞書を書き換えて検証する。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = "management.server.port=0")
class ReloadActuatorEndpointDictionaryTest {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    private static final String INITIAL_DICTIONARY = "顧客=customer\n名=name\n";

    private static final String UPDATED_DICTIONARY = "顧客=client\n名=name\n";

    private static Path dictionaryFile;

    @DynamicPropertySource
    static void dictionaryFiles(DynamicPropertyRegistry registry) throws IOException {
        dictionaryFile = Files.createTempFile("pnamegen-reload-", ".properties");
        Files.writeString(dictionaryFile, INITIAL_DICTIONARY, StandardCharsets.UTF_8);
        registry.add("pnamegen.web.dictionary-files", dictionaryFile::toString);
    }

    @AfterAll
    static void cleanUp() throws IOException {
        CLIENT.close();
        Files.deleteIfExists(dictionaryFile);
    }

    @LocalServerPort
    private int serverPort;

    @LocalManagementPort
    private int managementPort;

    /** 各テストの前に辞書ファイルを初期内容に戻し、再読み込みしておく。 */
    @BeforeEach
    void resetDictionary() throws Exception {
        Files.writeString(dictionaryFile, INITIAL_DICTIONARY, StandardCharsets.UTF_8);
        assertEquals(204, reload().statusCode());
    }

    private HttpResponse<String> reload() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("http://127.0.0.1:" + managementPort + "/actuator/reload"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private String convert(String input) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + serverPort + "/api/convert"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"input\":\"" + input + "\",\"case\":\"camelCase\"}", StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(200, response.statusCode(), response.body());
        return response.body();
    }

    @Test
    void reloadedDictionaryIsUsedForSubsequentConversions() throws Exception {
        Files.writeString(dictionaryFile, UPDATED_DICTIONARY, StandardCharsets.UTF_8);
        // ファイルの変更は自動検知しないため、再読み込みするまでは以前の辞書で変換する
        assertEquals("{\"input\":\"顧客名\",\"output\":\"customerName\"}", convert("顧客名"));

        assertEquals(204, reload().statusCode());

        assertEquals("{\"input\":\"顧客名\",\"output\":\"clientName\"}", convert("顧客名"));
    }

    @Test
    void failedReloadReturnsServerErrorAndKeepsPreviousDictionary() throws Exception {
        Files.writeString(dictionaryFile, UPDATED_DICTIONARY, StandardCharsets.UTF_8);
        assertEquals(204, reload().statusCode());
        Files.delete(dictionaryFile);

        HttpResponse<String> response = reload();

        // 失敗時は500と、理由を示すJSON(ファイルパス等の詳細は含めない)を返す
        assertEquals(500, response.statusCode());
        assertEquals("{\"error\":\"" + ReloadActuatorEndpoint.FAILURE_MESSAGE + "\"}", response.body());
        // 再読み込みに失敗しても、直前に読み込んだ辞書で変換を続ける
        assertEquals("{\"input\":\"顧客名\",\"output\":\"clientName\"}", convert("顧客名"));
    }

    @Test
    void reloadDoesNotAcceptGetRequest() throws Exception {
        // 再読み込みは@WriteOperation(POST)のみ提供するため、GETは受け付けない(4xx)
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("http://127.0.0.1:" + managementPort + "/actuator/reload"))
                .GET()
                .build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertTrue(response.statusCode() >= 400 && response.statusCode() < 500, "status=" + response.statusCode());
    }
}
