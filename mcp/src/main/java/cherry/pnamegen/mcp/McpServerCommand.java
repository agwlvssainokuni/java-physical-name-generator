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
import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * mcpの唯一のコマンド。オプションの定義と検証、辞書の読み込み、標準入出力で通信するMCPサーバの起動を担う。
 */
@Command(name = "pnamegen-mcp", mixinStandardHelpOptions = true, versionProvider = VersionProvider.class,
        description = "日本語論理名から物理名への変換を提供する、MCP(Model Context Protocol)サーバを起動します。"
                + "標準入出力で通信し、標準入力が閉じられると終了します。")
public class McpServerCommand implements Callable<Integer> {

    /** {@code --dictionary}省略時の既定値を指定するシステムプロパティ名(cli・webと共通)。 */
    static final String DEFAULT_DICTIONARY_PROPERTY = "pnamegen.dictionary";

    /** {@code --dictionary}省略時の既定値を指定する環境変数名(cli・webと共通)。 */
    static final String DEFAULT_DICTIONARY_ENV = "PNAMEGEN_DICTIONARY";

    /**
     * 複数回の指定とカンマ区切りの指定のどちらも受け付ける(先に指定したものほど優先)。省略時の既定値は、
     * システムプロパティ{@value #DEFAULT_DICTIONARY_PROPERTY}、環境変数{@value #DEFAULT_DICTIONARY_ENV}の順に解決する
     * (いずれも未設定の場合は辞書なし)。cli・webと同様に、各パスの前後の空白は除き、空の要素は無視する。
     */
    @Option(names = "--dictionary", split = ",", paramLabel = "<dictionaryFile>",
            defaultValue = "${sys:" + DEFAULT_DICTIONARY_PROPERTY + ":-${env:" + DEFAULT_DICTIONARY_ENV + "}}",
            description = "辞書ファイル(.properties/.csv/.tsv)。複数回指定またはカンマ区切りで複数指定可(先に指定したものほど優先)")
    private List<String> dictionaryFiles = new ArrayList<>();

    @Override
    public Integer call() {
        DictionaryStore dictionaries;
        try {
            dictionaries = new DictionaryStore(dictionaryPaths());
        } catch (IllegalArgumentException | PhysicalNameConversionException e) {
            System.err.println("エラー: " + ErrorMessages.describe(e));
            return 1;
        }
        // 標準出力はMCPの通信専用のため、以降、ライブラリ等が標準出力に書いた内容は標準エラー出力に出す
        PrintStream protocolOutput = System.out;
        System.setOut(System.err);
        PnamegenMcpServer.start(
                new StdioServerTransportProvider(McpJsonDefaults.getMapper(), System.in, protocolOutput), dictionaries);
        return 0;
    }

    /**
     * @throws IllegalArgumentException 辞書ファイルが存在しない場合
     */
    private List<Path> dictionaryPaths() {
        List<Path> paths = dictionaryFiles.stream()
                .map(String::strip)
                .filter(path -> !path.isEmpty())
                .map(Path::of)
                .toList();
        for (Path path : paths) {
            if (!Files.exists(path)) {
                throw new IllegalArgumentException("辞書ファイルが見つかりません: " + path);
            }
        }
        return paths;
    }
}
