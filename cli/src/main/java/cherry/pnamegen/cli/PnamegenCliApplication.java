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

package cherry.pnamegen.cli;

import picocli.CommandLine;

/**
 * cliのエントリポイント。コマンドライン引数の解釈と実行を{@link ConvertCommand}(picocli)に委ね、
 * その終了コードでJVMを終了する。
 */
public class PnamegenCliApplication {

    public static void main(String[] args) {
        System.exit(new CommandLine(new ConvertCommand()).execute(args));
    }
}
