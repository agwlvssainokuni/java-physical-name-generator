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
