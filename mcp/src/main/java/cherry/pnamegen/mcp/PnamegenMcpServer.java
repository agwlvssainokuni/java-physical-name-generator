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
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.ServerCapabilities;
import io.modelcontextprotocol.spec.McpServerTransportProvider;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * {@link PnamegenTool}群をMCPサーバとして公開する。プロトコルの処理と、入出力のスキーマによる検証はMCP SDKが担う。
 */
class PnamegenMcpServer {

    private PnamegenMcpServer() {
    }

    /**
     * サーバを起動する。起動後は{@code transport}のスレッドで動作し、このメソッドはすぐに戻る。
     */
    static McpSyncServer start(McpServerTransportProvider transport, DictionaryStore dictionaries) {
        List<PnamegenTool> tools = List.of(
                new ConvertNamesTool(dictionaries),
                new LookupTermsTool(dictionaries),
                new ReloadDictionaryTool(dictionaries));
        return McpServer.sync(transport)
                .serverInfo("pnamegen", VersionProvider.version())
                .instructions(instructions(dictionaries.paths()))
                .capabilities(ServerCapabilities.builder().tools(false).build())
                .validateToolInputs(true)
                .tools(tools.stream().map(PnamegenMcpServer::specification).toList())
                .build();
    }

    private static SyncToolSpecification specification(PnamegenTool tool) {
        return SyncToolSpecification.builder()
                .tool(tool.definition())
                .callHandler((exchange, request) -> {
                    Map<String, Object> arguments = request.arguments();
                    return call(tool, new ToolArguments(arguments == null ? Map.of() : arguments));
                })
                .build();
    }

    private static CallToolResult call(PnamegenTool tool, ToolArguments arguments) {
        try {
            // 同じ内容のテキスト(JSON)は、構造化出力に非対応のクライアントのためにMCP SDKが付け加える
            return CallToolResult.builder().structuredContent(tool.call(arguments)).build();
        } catch (PhysicalNameConversionException e) {
            return CallToolResult.builder().addTextContent(ErrorMessages.describe(e)).isError(true).build();
        }
    }

    /**
     * AIエージェントに示す、このサーバの使い方。辞書ファイルの場所は、エージェントが編集できるよう絶対パスで示す。
     */
    static String instructions(List<Path> dictionaryPaths) {
        String files = dictionaryPaths.isEmpty() ? " なし(すべての日本語をローマ字で変換する)"
                : dictionaryPaths.stream()
                        .map(path -> "\n- " + path.toAbsolutePath().normalize())
                        .collect(Collectors.joining());
        return """
                日本語の論理名(テーブル・カラム・項目・クラス等の名前)を、辞書に基づいて物理名に変換する。\
                命名を辞書で揃えるため、訳語を自分で考える前にこのサーバを使う。

                1. convert_namesで変換する。
                2. 結果のunregisteredTermsは、辞書になくローマ字にした語。空でなければ、lookup_termsで関連する登録済みの訳語を調べ、それと揃う訳語を決める。
                3. 訳語を辞書ファイルに追記し、reload_dictionaryで反映してから変換し直す。辞書ファイルを書き換えるツールはないため、ファイルを直接編集する。

                辞書ファイル(先のものほど優先):""" + files;
    }
}
