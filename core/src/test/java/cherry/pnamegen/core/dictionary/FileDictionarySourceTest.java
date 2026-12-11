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

package cherry.pnamegen.core.dictionary;

import cherry.pnamegen.core.PhysicalNameConversionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FileDictionarySourceTest {

    @TempDir
    Path tempDir;

    @Test
    void ofResolvesFormatFromExtension() {
        assertEquals(DictionaryFormat.PROPERTIES, FileDictionarySource.of(Path.of("dict.properties")).format());
        assertEquals(DictionaryFormat.CSV, FileDictionarySource.of(Path.of("dict.csv")).format());
        assertEquals(DictionaryFormat.TSV, FileDictionarySource.of(Path.of("dict.tsv")).format());
    }

    @Test
    void ofThrowsForUnsupportedExtension() {
        assertThrows(PhysicalNameConversionException.class, () -> FileDictionarySource.of(Path.of("dict.txt")));
    }

    @Test
    void loadReadsTheFileAsUtf8() throws IOException {
        Path file = tempDir.resolve("dict.csv");
        Files.writeString(file, "顧客,customer\n", StandardCharsets.UTF_8);

        assertEquals(List.of(new DictionaryEntry("顧客", "customer")), FileDictionarySource.of(file).load());
    }

    @Test
    void loadReflectsTheLatestFileContentOnEveryCall() throws IOException {
        Path file = tempDir.resolve("dict.csv");
        Files.writeString(file, "顧客,customer\n", StandardCharsets.UTF_8);
        FileDictionarySource source = FileDictionarySource.of(file);
        source.load();

        Files.writeString(file, "顧客,client\n", StandardCharsets.UTF_8);

        assertEquals(List.of(new DictionaryEntry("顧客", "client")), source.load());
    }

    @Test
    void loadWrapsIoFailureInConversionException() {
        // 生成後にファイルが消えた(リロード時など)場合も、PhysicalNameConversionExceptionとして通知する
        FileDictionarySource source = FileDictionarySource.of(tempDir.resolve("missing.csv"));

        assertThrows(PhysicalNameConversionException.class, source::load);
    }
}
