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

import cherry.pnamegen.core.CaseStyle;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * 解決済みのコマンドライン引数。
 *
 * @param inputFiles       入力ファイル群(0件の場合は標準入力から読み込む)
 * @param dictionaryFiles  辞書ファイル群(0件の場合あり)
 * @param outputFile       出力先ファイル(未指定なら標準出力に書き出す)
 * @param caseStyle        出力する物理名のケーススタイル(既定値解決済み)
 * @param delimiter        入出力の区切り文字(既定値解決済み)
 * @param showUnregistered 辞書に登録されていない語を、出力の3列目に追加するか
 */
public record CliArguments(
        List<Path> inputFiles,
        List<Path> dictionaryFiles,
        Optional<Path> outputFile,
        CaseStyle caseStyle,
        String delimiter,
        boolean showUnregistered) {
}
