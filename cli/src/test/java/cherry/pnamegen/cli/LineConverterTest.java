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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
                List.of(input), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, ",");

        lineConverter.convert(arguments, sampleConverter());

        assertEquals("顧客,customer" + System.lineSeparator(), Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void concatenatesMultipleInputFilesInOrder(@TempDir Path tempDir) throws IOException {
        Path input1 = tempDir.resolve("in1.txt");
        Path input2 = tempDir.resolve("in2.txt");
        Files.writeString(input1, "顧客\n", StandardCharsets.UTF_8);
        Files.writeString(input2, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        CliArguments arguments = new CliArguments(
                List.of(input1, input2), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, "\t");

        lineConverter.convert(arguments, sampleConverter());

        String expected = "顧客\tcustomer" + System.lineSeparator() + "顧客\tcustomer" + System.lineSeparator();
        assertEquals(expected, Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void convertsEveryLineAcceptingCrLfAndMissingFinalNewline(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\r\n顧客名\r\n検索", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        CliArguments arguments = new CliArguments(
                List.of(input), List.of(), Optional.of(output), CaseStyle.SNAKE_CASE, "\t");

        lineConverter.convert(arguments, sampleConverter());

        String sep = System.lineSeparator();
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
                List.of(input), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, ",");

        lineConverter.convert(arguments, sampleConverter());

        assertEquals("顧客,customer" + System.lineSeparator(), Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void blankLineProducesDelimiterOnlyLine(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        CliArguments arguments = new CliArguments(
                List.of(input), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, ",");

        lineConverter.convert(arguments, sampleConverter());

        assertEquals("," + System.lineSeparator(), Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void appendsPhysicalNameWithMultiCharacterDelimiter(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        CliArguments arguments = new CliArguments(
                List.of(input), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, " => ");

        lineConverter.convert(arguments, sampleConverter());

        assertEquals("顧客 => customer" + System.lineSeparator(), Files.readString(output, StandardCharsets.UTF_8));
    }
}
