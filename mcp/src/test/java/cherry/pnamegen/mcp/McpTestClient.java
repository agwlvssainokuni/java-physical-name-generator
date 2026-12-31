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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * テスト用: JSON-RPCのメッセージを1行ずつ送受信する最小限のMCPクライアント。サーバの出力をそのまま検証するため、
 * MCP SDKのクライアントは使わない。
 */
class McpTestClient implements AutoCloseable {

    private final BufferedReader fromServer;
    private final OutputStream toServer;
    private int lastId;

    McpTestClient(InputStream fromServer, OutputStream toServer) {
        this.fromServer = new BufferedReader(new InputStreamReader(fromServer, StandardCharsets.UTF_8));
        this.toServer = toServer;
    }

    /** 初期化の手順を行い、{@code initialize}の結果を返す。 */
    Map<String, Object> initialize() throws IOException {
        Map<String, Object> response = request("initialize", Map.of(
                "protocolVersion", "2025-11-25",
                "capabilities", Map.of(),
                "clientInfo", Map.of("name", "test", "version", "1.0")));
        send(Map.of("jsonrpc", "2.0", "method", "notifications/initialized"));
        return object(response, "result");
    }

    /** ツールを呼び出し、{@code tools/call}の結果を返す。 */
    Map<String, Object> callTool(String name, Map<String, Object> arguments) throws IOException {
        return object(request("tools/call", Map.of("name", name, "arguments", arguments)), "result");
    }

    /** 要求を送り、応答のメッセージ全体を返す。 */
    Map<String, Object> request(String method, Map<String, Object> params) throws IOException {
        int id = ++lastId;
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("jsonrpc", "2.0");
        message.put("id", id);
        message.put("method", method);
        message.put("params", params);
        send(message);
        String line = fromServer.readLine();
        if (line == null) {
            throw new IOException("サーバの出力が終わっている");
        }
        Map<String, Object> response = McpJsonDefaults.getMapper().readValue(line, new TypeRef<>() {
        });
        if (!Integer.valueOf(id).equals(response.get("id"))) {
            throw new IOException("要求に対する応答ではない: " + line);
        }
        return response;
    }

    private void send(Map<String, Object> message) throws IOException {
        String json = McpJsonDefaults.getMapper().writeValueAsString(message);
        toServer.write((json + "\n").getBytes(StandardCharsets.UTF_8));
        toServer.flush();
    }

    /** サーバの出力の残りをすべて読む(サーバが終了するまで待つ)。 */
    String remainingOutput() throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int c = fromServer.read(); c >= 0; c = fromServer.read()) {
            sb.append((char) c);
        }
        return sb.toString();
    }

    /** サーバへの入力を閉じる。 */
    @Override
    public void close() throws IOException {
        toServer.close();
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> object(Map<String, Object> json, String key) {
        return (Map<String, Object>) json.get(key);
    }

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> objects(Map<String, Object> json, String key) {
        return (List<Map<String, Object>>) json.get(key);
    }

    /** ツールの結果に含まれる、ただ1つのテキスト。 */
    static String text(Map<String, Object> result) {
        List<Map<String, Object>> content = objects(result, "content");
        if (content.size() != 1) {
            throw new AssertionError("contentが1件ではない: " + content);
        }
        return (String) content.getFirst().get("text");
    }
}
