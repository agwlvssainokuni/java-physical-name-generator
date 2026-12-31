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
import cherry.pnamegen.core.PhysicalNameConverter;
import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionarySource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LineConverterTest {

    private final LineConverter lineConverter = new LineConverter();

    private static PhysicalNameConverter sampleConverter() {
        DictionarySource source = () -> List.of(new DictionaryEntry("顧客", "customer"));
        return new PhysicalNameConverter(List.of(source));
    }

    @Test
    void appendsPhysicalNameWithDelimiter(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        CliArguments arguments = new CliArguments(
                List.of(input), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, ",", false);

        lineConverter.convert(arguments, sampleConverter());

        assertEquals("顧客,customer" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void concatenatesMultipleInputFilesInOrder(@TempDir Path tempDir) throws IOException {
        Path input1 = tempDir.resolve("in1.txt");
        Path input2 = tempDir.resolve("in2.txt");
        Files.writeString(input1, "顧客\n", StandardCharsets.UTF_8);
        Files.writeString(input2, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        CliArguments arguments = new CliArguments(
                List.of(input1, input2), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, "\t", false);

        lineConverter.convert(arguments, sampleConverter());

        String expected = "顧客\tcustomer" + "\n" + "顧客\tcustomer" + "\n";
        assertEquals(expected, Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void convertsEveryLineAcceptingCrLfAndMissingFinalNewline(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\r\n顧客名\r\n検索", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        CliArguments arguments = new CliArguments(
                List.of(input), List.of(), Optional.of(output), CaseStyle.SNAKE_CASE, "\t", false);

        lineConverter.convert(arguments, sampleConverter());

        String sep = "\n";
        assertEquals("顧客\tcustomer" + sep + "顧客名\tcustomer_na" + sep + "検索\tkensaku" + sep,
                Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void overwritesExistingOutputFile(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");
        Files.writeString(output, "古い内容\n古い内容\n", StandardCharsets.UTF_8);

        CliArguments arguments = new CliArguments(
                List.of(input), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, ",", false);

        lineConverter.convert(arguments, sampleConverter());

        assertEquals("顧客,customer" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void blankLineProducesDelimiterOnlyLine(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        CliArguments arguments = new CliArguments(
                List.of(input), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, ",", false);

        lineConverter.convert(arguments, sampleConverter());

        assertEquals("," + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void appendsPhysicalNameWithMultiCharacterDelimiter(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        CliArguments arguments = new CliArguments(
                List.of(input), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, " => ", false);

        lineConverter.convert(arguments, sampleConverter());

        assertEquals("顧客 => customer" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void appendsUnregisteredTermsAsThirdColumn(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客の検索機能\n顧客\n\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        CliArguments arguments = new CliArguments(
                List.of(input), List.of(), Optional.of(output), CaseStyle.SNAKE_CASE, ",", true);

        lineConverter.convert(arguments, sampleConverter());

        // 未登録語がない行・空行も、列数を揃えるため3列目を空として出力する
        assertEquals("顧客の検索機能,customer_kensaku_kinou,検索 機能\n顧客,customer,\n,,\n",
                Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void doesNotCloseStandardInputAndOutput() throws IOException {
        // 標準入力・標準出力はプロセス全体で共有されるため、変換の後も閉じずに使える状態を保つ
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        AtomicBoolean inClosed = new AtomicBoolean();
        AtomicBoolean outClosed = new AtomicBoolean();
        ByteArrayOutputStream outContent = new ByteArrayOutputStream() {
            @Override
            public void close() {
                outClosed.set(true);
            }
        };
        try {
            System.setIn(new ByteArrayInputStream("顧客\n".getBytes(StandardCharsets.UTF_8)) {
                @Override
                public void close() {
                    inClosed.set(true);
                }
            });
            System.setOut(new PrintStream(outContent, false, StandardCharsets.UTF_8));

            lineConverter.convert(new CliArguments(List.of(), List.of(), Optional.empty(),
                    CaseStyle.LOWER_CAMEL_CASE, ",", false), sampleConverter());
            System.out.flush();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        assertEquals("顧客,customer" + "\n", outContent.toString(StandardCharsets.UTF_8));
        assertFalse(inClosed.get(), "標準入力が閉じられた");
        assertFalse(outClosed.get(), "標準出力が閉じられた");
    }

    @Test
    void writesLfLineEndingsRegardlessOfOs(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\r\n顧客\r\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        lineConverter.convert(new CliArguments(List.of(input), List.of(), Optional.of(output),
                CaseStyle.LOWER_CAMEL_CASE, ",", false), sampleConverter());

        assertEquals("顧客,customer\n顧客,customer\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void skipsLeadingByteOrderMarkOfInputFile(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "\uFEFF顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        lineConverter.convert(new CliArguments(List.of(input), List.of(), Optional.of(output),
                CaseStyle.LOWER_CAMEL_CASE, ",", false), sampleConverter());

        // BOMは論理名の一部として扱わない(出力に残らない)
        assertEquals("顧客,customer\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void rejectsNonUtf8InputFileWithFileNameAndLineNumber(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        // 2行目のみShift_JISで書き込む(UTF-8として不正なバイト列になる)
        byte[] line1 = "顧客\n".getBytes(StandardCharsets.UTF_8);
        byte[] line2 = "検索\n".getBytes(Charset.forName("Shift_JIS"));
        byte[] content = Arrays.copyOf(line1, line1.length + line2.length);
        System.arraycopy(line2, 0, content, line1.length, line2.length);
        Files.write(input, content);
        Path output = tempDir.resolve("out.txt");

        InvalidInputException e = assertThrows(InvalidInputException.class, () -> lineConverter.convert(
                new CliArguments(List.of(input), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, ",", false),
                sampleConverter()));

        assertEquals("入力ファイル(" + input + ")にUTF-8として解釈できないバイト列があります(2行目)。文字コードをUTF-8にしてください",
                e.getMessage());
    }
}
