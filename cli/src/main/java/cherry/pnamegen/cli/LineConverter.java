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

import cherry.pnamegen.core.ConversionResult;
import cherry.pnamegen.core.PhysicalNameConverter;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * 入力(ファイル群またはstdin)から1行ずつ論理名を読み込み、{@link PhysicalNameConverter}で変換した
 * 物理名を追記して、出力(ファイルまたはstdout)に書き出す。空行も1行として扱い、区切り文字のみの行を出力する
 * (入力と出力の行を1対1に対応させるため)。{@link CliArguments#showUnregistered()}の場合は、辞書に登録されていない語を
 * 空白区切りで3列目に追加する(未登録語がない行・空行も、3列目を空として区切り文字は出力する)。
 * <ul>
 * <li>入力はUTF-8として厳密に読む。先頭のBOMは読み飛ばし、不正なバイト列を含む場合は入力元と行番号を示して
 * {@link InvalidInputException}を送出する(文字化けしたまま変換を続けることはしない)。行番号を正確に示すため、
 * 入力は1つずつ全体を読み込んでから変換する。</li>
 * <li>入力の改行はLF・CRLF・CRのいずれも受け付け、出力の改行はOSに関わらずLFとする。</li>
 * <li>開いたファイルは閉じるが、標準入力・標準出力は閉じない(出力はフラッシュのみ行う)。</li>
 * </ul>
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
            convertText(StrictUtf8.decode(System.in.readAllBytes(), "標準入力"), writer, arguments, converter);
            return;
        }
        for (Path inputFile : arguments.inputFiles()) {
            String text = StrictUtf8.decode(Files.readAllBytes(inputFile), "入力ファイル(" + inputFile + ")");
            convertText(text, writer, arguments, converter);
        }
    }

    private void convertText(String text, BufferedWriter writer, CliArguments arguments,
                             PhysicalNameConverter converter) throws IOException {
        for (String line : (Iterable<String>) text.lines()::iterator) {
            writer.write(convertLine(line, arguments, converter));
            writer.write('\n');
        }
    }

    private static String convertLine(String line, CliArguments arguments, PhysicalNameConverter converter) {
        if (!arguments.showUnregistered()) {
            return converter.convertLine(line, arguments.caseStyle(), arguments.delimiter());
        }
        ConversionResult result = converter.convertWithDetails(line, arguments.caseStyle());
        // 未登録語は空白・記号を含まない(分割の際に区切りとして除かれる)ため、空白で連結しても曖昧にならない
        return String.join(arguments.delimiter(), line, result.output(),
                String.join(" ", result.unregisteredTerms()));
    }
}
