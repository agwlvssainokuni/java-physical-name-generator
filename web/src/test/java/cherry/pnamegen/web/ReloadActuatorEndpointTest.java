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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalManagementPort;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 辞書リロード({@code POST /actuator/reload})が、アプリケーション本体とは別の管理用ポート(ループバックアドレス)
 * でのみ提供されることを、実際にサーバを起動して検証する(MockMvcではポートの分離を検証できないため)。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "pnamegen.web.dictionary-files=src/test/resources/dictionary/sample.properties",
        // 管理用ポートも空いているポートを使う(アドレスはapplication.ymlの127.0.0.1のまま)
        "management.server.port=0"})
class ReloadActuatorEndpointTest {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    @AfterAll
    static void closeClient() {
        CLIENT.close();
    }

    @LocalServerPort
    private int serverPort;

    @LocalManagementPort
    private int managementPort;

    @Value("${management.server.address}")
    private String managementAddress;

    private static int post(int port, String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    @Test
    void managementServerListensOnLoopbackAddressOnly() {
        assertEquals("127.0.0.1", managementAddress);
    }

    @Test
    void reloadsOnManagementPortWithoutAuthenticationOrCsrfToken() throws Exception {
        assertEquals(204, post(managementPort, "/actuator/reload"));
    }

    @Test
    void reloadIsNotAvailableOnApplicationPort() throws Exception {
        assertEquals(404, post(serverPort, "/actuator/reload"));
    }

    @Test
    void securityFilterChainAlsoAppliesToTheManagementPort() throws Exception {
        // 管理用ポート(子コンテキスト)の応答にもSecurityConfigのヘッダが付く
        // = CSRF対象外の設定により受理されている(フィルタが適用されていないのではない)
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("http://127.0.0.1:" + managementPort + "/actuator/reload"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<Void> response = CLIENT.send(request, HttpResponse.BodyHandlers.discarding());

        assertEquals(204, response.statusCode());
        assertEquals("default-src 'self'", response.headers().firstValue("Content-Security-Policy").orElse(null));
        assertEquals("DENY", response.headers().firstValue("X-Frame-Options").orElse(null));
        assertEquals("nosniff", response.headers().firstValue("X-Content-Type-Options").orElse(null));
    }
}
