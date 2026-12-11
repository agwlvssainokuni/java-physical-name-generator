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

import cherry.pnamegen.core.PhysicalNameConverter;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * 入力(ファイル群またはstdin)から1行ずつ論理名を読み込み、{@link PhysicalNameConverter}で変換した
 * 物理名を追記して、出力(ファイルまたはstdout)に書き出す。空行も1行として扱い、区切り文字のみの行を出力する
 * (入力と出力の行を1対1に対応させるため)。
 * <p>
 * 開いたファイルは閉じるが、標準入力・標準出力は閉じない(出力はフラッシュのみ行う)。
 */
public class LineConverter {

    public void convert(CliArguments arguments, PhysicalNameConverter converter) throws IOException {
        Optional<Path> outputFile = arguments.outputFile();
        if (outputFile.isPresent()) {
            try (BufferedWriter writer = Files.newBufferedWriter(outputFile.get(), StandardCharsets.UTF_8)) {
                convertInputs(writer, arguments, converter);
            }
        } else {
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8));
            convertInputs(writer, arguments, converter);
            writer.flush();
        }
    }

    private void convertInputs(BufferedWriter writer, CliArguments arguments, PhysicalNameConverter converter)
            throws IOException {
        if (arguments.inputFiles().isEmpty()) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            convertLines(reader, writer, arguments, converter);
            return;
        }
        for (Path inputFile : arguments.inputFiles()) {
            try (BufferedReader reader = Files.newBufferedReader(inputFile, StandardCharsets.UTF_8)) {
                convertLines(reader, writer, arguments, converter);
            }
        }
    }

    private void convertLines(BufferedReader reader, BufferedWriter writer, CliArguments arguments,
                               PhysicalNameConverter converter) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            writer.write(converter.convertLine(line, arguments.caseStyle(), arguments.delimiter()));
            writer.newLine();
        }
    }
}
