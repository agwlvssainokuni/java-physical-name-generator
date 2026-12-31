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

import picocli.CommandLine;

/**
 * mcpのエントリポイント。コマンドライン引数の解釈とサーバの起動を{@link McpServerCommand}(picocli)に委ねる。
 */
public class PnamegenMcpApplication {

    /**
     * サーバは別のスレッドで動作するため、起動に成功した場合はJVMを終了せずに戻る。クライアントが標準入力を閉じると
     * サーバのスレッドが終了し、それに伴ってJVMも終了する。
     */
    public static void main(String[] args) {
        int exitCode = new CommandLine(new McpServerCommand()).execute(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
