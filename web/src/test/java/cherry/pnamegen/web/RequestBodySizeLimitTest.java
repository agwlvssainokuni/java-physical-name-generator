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
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JSON APIのリクエストボディの大きさの制限を、実際にサーバを起動して検証する
 * (Content-Lengthを伴わないチャンク転送はMockMvcでは再現できないため)。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "pnamegen.web.dictionary-files=src/test/resources/dictionary/sample.properties",
        "management.server.port=0"})
class RequestBodySizeLimitTest {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    @AfterAll
    static void closeClient() {
        CLIENT.close();
    }

    @LocalServerPort
    private int port;

    /** 上限を超える大きさのJSON(論理名に空白を詰めて大きくする)。 */
    private static byte[] oversizedJson() {
        return jsonOfSize((int) RequestBodySizeLimitFilter.MAX_BODY_BYTES + 1024);
    }

    /** ちょうど指定バイト数のJSON(末尾の空白で大きさを調整する)。 */
    private static byte[] jsonOfSize(int size) {
        byte[] head = "{\"input\":\"顧客名\",\"case\":\"camelCase\"".getBytes(StandardCharsets.UTF_8);
        byte[] json = new byte[size];
        Arrays.fill(json, (byte) ' ');
        System.arraycopy(head, 0, json, 0, head.length);
        json[size - 1] = '}';
        return json;
    }

    private HttpResponse<String> post(HttpRequest.BodyPublisher body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/convert"))
                .header("Content-Type", "application/json")
                .POST(body)
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    @Test
    void rejectsOversizedBodyWithContentLength() throws Exception {
        HttpResponse<String> response = post(HttpRequest.BodyPublishers.ofByteArray(oversizedJson()));

        assertEquals(413, response.statusCode());
        assertEquals("{\"error\":\"" + RequestBodySizeLimitFilter.MESSAGE + "\"}", response.body());
    }

    @Test
    void rejectsOversizedBodyWithJsonContentType() throws Exception {
        HttpResponse<String> response = post(HttpRequest.BodyPublishers.ofByteArray(oversizedJson()));

        assertEquals(413, response.statusCode());
        MediaType contentType = MediaType.parseMediaType(response.headers().firstValue("Content-Type").orElseThrow());
        assertTrue(contentType.isCompatibleWith(MediaType.APPLICATION_JSON), contentType.toString());
        assertEquals(StandardCharsets.UTF_8, contentType.getCharset());
    }

    @Test
    void acceptsBodyOfExactlyTheLimit() throws Exception {
        HttpResponse<String> response = post(HttpRequest.BodyPublishers.ofByteArray(
                jsonOfSize((int) RequestBodySizeLimitFilter.MAX_BODY_BYTES)));

        assertEquals(200, response.statusCode());
    }

    @Test
    void rejectsBodyOfOneByteOverTheLimit() throws Exception {
        HttpResponse<String> response = post(HttpRequest.BodyPublishers.ofByteArray(
                jsonOfSize((int) RequestBodySizeLimitFilter.MAX_BODY_BYTES + 1)));

        assertEquals(413, response.statusCode());
    }

    @Test
    void rejectsOversizedChunkedBody() throws Exception {
        // ofInputStreamは長さが不明なため、チャンク転送(Content-Lengthなし)で送信される
        HttpResponse<String> response = post(HttpRequest.BodyPublishers.ofInputStream(
                () -> new ByteArrayInputStream(oversizedJson())));

        assertEquals(413, response.statusCode());
        assertTrue(response.body().contains(RequestBodySizeLimitFilter.MESSAGE), response.body());
    }

    @Test
    void acceptsChunkedBodyOfExactlyTheLimit() throws Exception {
        byte[] json = jsonOfSize((int) RequestBodySizeLimitFilter.MAX_BODY_BYTES);
        HttpResponse<String> response = post(HttpRequest.BodyPublishers.ofInputStream(
                () -> new ByteArrayInputStream(json)));

        assertEquals(200, response.statusCode());
    }

    @Test
    void rejectsChunkedBodyOfOneByteOverTheLimit() throws Exception {
        byte[] json = jsonOfSize((int) RequestBodySizeLimitFilter.MAX_BODY_BYTES + 1);
        HttpResponse<String> response = post(HttpRequest.BodyPublishers.ofInputStream(
                () -> new ByteArrayInputStream(json)));

        assertEquals(413, response.statusCode());
    }

    @Test
    void acceptsChunkedBodyWithinTheLimit() throws Exception {
        byte[] json = "{\"input\":\"顧客名\",\"case\":\"camelCase\"}".getBytes(StandardCharsets.UTF_8);
        HttpResponse<String> response = post(HttpRequest.BodyPublishers.ofInputStream(
                () -> new ByteArrayInputStream(json)));

        assertEquals(200, response.statusCode());
        assertEquals("{\"input\":\"顧客名\",\"output\":\"customerName\"}", response.body());
    }
}
