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
 * 物理名を追記して、出力(ファイルまたはstdout)に書き出す。
 */
public class LineConverter {

    public void convert(CliArguments arguments, PhysicalNameConverter converter) throws IOException {
        try (BufferedWriter writer = openWriter(arguments.outputFile())) {
            if (arguments.inputFiles().isEmpty()) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                    convertLines(reader, writer, arguments, converter);
                }
            } else {
                for (Path inputFile : arguments.inputFiles()) {
                    try (BufferedReader reader = Files.newBufferedReader(inputFile, StandardCharsets.UTF_8)) {
                        convertLines(reader, writer, arguments, converter);
                    }
                }
            }
        }
    }

    private void convertLines(BufferedReader reader, BufferedWriter writer, CliArguments arguments,
                               PhysicalNameConverter converter) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            String physicalName = converter.convert(line, arguments.caseStyle());
            writer.write(line);
            writer.write(arguments.delimiter());
            writer.write(physicalName);
            writer.newLine();
        }
    }

    private BufferedWriter openWriter(Optional<Path> outputFile) throws IOException {
        if (outputFile.isPresent()) {
            return Files.newBufferedWriter(outputFile.get(), StandardCharsets.UTF_8);
        }
        return new BufferedWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8));
    }
}
