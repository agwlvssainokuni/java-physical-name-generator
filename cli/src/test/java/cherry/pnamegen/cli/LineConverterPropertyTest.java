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
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 出力行が「元の行 + 区切り文字 + 物理名」の形式になるという不変条件を検証する(BR-cli-3)。
 */
class LineConverterPropertyTest {

    private final LineConverter lineConverter = new LineConverter();

    private static PhysicalNameConverter converter() {
        DictionarySource source = () -> List.of(new DictionaryEntry("顧客", "customer", 0));
        return new PhysicalNameConverter(List.of(source));
    }

    @Provide
    Arbitrary<String> logicalName() {
        return Arbitraries.strings().withChars("顧客名検索abcABC123").ofMinLength(1).ofMaxLength(10);
    }

    @Provide
    Arbitrary<String> singleCharDelimiter() {
        return Arbitraries.of(",", "\t", ";", "|");
    }

    @Property
    void outputLineIsOriginalPlusDelimiterPlusPhysicalName(
            @ForAll("logicalName") String logicalName,
            @ForAll("singleCharDelimiter") String delimiter) throws IOException {
        Path tempDir = Files.createTempDirectory("line-converter-property-test");
        try {
            Path input = tempDir.resolve("in.txt");
            Files.writeString(input, logicalName + "\n", StandardCharsets.UTF_8);
            Path output = tempDir.resolve("out.txt");

            PhysicalNameConverter converter = converter();
            CliArguments arguments = new CliArguments(
                    List.of(input), List.of(), Optional.of(output), CaseStyle.LOWER_CAMEL_CASE, delimiter);
            lineConverter.convert(arguments, converter);

            String expectedPhysicalName = converter.convert(logicalName, CaseStyle.LOWER_CAMEL_CASE);
            String expectedLine = logicalName + delimiter + expectedPhysicalName + System.lineSeparator();
            assertEquals(expectedLine, Files.readString(output, StandardCharsets.UTF_8));
        } finally {
            Files.deleteIfExists(tempDir.resolve("in.txt"));
            Files.deleteIfExists(tempDir.resolve("out.txt"));
            Files.deleteIfExists(tempDir);
        }
    }
}
