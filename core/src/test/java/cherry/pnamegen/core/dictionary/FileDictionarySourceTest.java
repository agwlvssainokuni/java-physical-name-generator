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
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    void loadSkipsLeadingByteOrderMark() throws IOException {
        Path file = tempDir.resolve("dict.csv");
        Files.writeString(file, "\uFEFF顧客,customer\n名,name\n", StandardCharsets.UTF_8);

        assertEquals(List.of(new DictionaryEntry("顧客", "customer"), new DictionaryEntry("名", "name")),
                FileDictionarySource.of(file).load());
    }

    @Test
    void loadRejectsNonUtf8ContentWithLineNumber() throws IOException {
        Path file = tempDir.resolve("dict.csv");
        // 2行目のみShift_JISで書き込む(UTF-8として不正なバイト列になる)
        byte[] line1 = "顧客,customer\n".getBytes(StandardCharsets.UTF_8);
        byte[] line2 = "名,name\n".getBytes(Charset.forName("Shift_JIS"));
        Files.write(file, concat(line1, line2));

        PhysicalNameConversionException e = assertThrows(PhysicalNameConversionException.class,
                () -> FileDictionarySource.of(file).load());

        assertTrue(e.getMessage().contains("UTF-8として解釈できないバイト列があります(2行目)"), e.getMessage());
        assertTrue(e.getMessage().contains(file.toString()), e.getMessage());
    }

    @Test
    void loadRejectsTruncatedMultiByteSequenceAtEndOfFile() throws IOException {
        Path file = tempDir.resolve("dict.csv");
        byte[] content = "顧客,customer\n名".getBytes(StandardCharsets.UTF_8);
        // 末尾の「名」(3バイト)の途中で切る
        Files.write(file, Arrays.copyOf(content, content.length - 1));

        PhysicalNameConversionException e = assertThrows(PhysicalNameConversionException.class,
                () -> FileDictionarySource.of(file).load());

        // 末尾で切れた場合も、不正なバイト列の場合と同じ形式のメッセージ(行番号・パスを含む)となる
        assertEquals("辞書ファイル(CSV形式)にUTF-8として解釈できないバイト列があります(2行目)。文字コードをUTF-8にしてください: "
                + file, e.getMessage());
    }

    @Test
    void loadAcceptsCrLfLineTerminators() throws IOException {
        Path file = tempDir.resolve("dict.tsv");
        Files.writeString(file, "顧客\tcustomer\r\n名\tname\r\n", StandardCharsets.UTF_8);

        assertEquals(List.of(new DictionaryEntry("顧客", "customer"), new DictionaryEntry("名", "name")),
                FileDictionarySource.of(file).load());
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] result = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }

    @Test
    void loadWrapsIoFailureInConversionException() {
        // 生成後にファイルが消えた(リロード時など)場合も、PhysicalNameConversionExceptionとして通知する
        FileDictionarySource source = FileDictionarySource.of(tempDir.resolve("missing.csv"));

        assertThrows(PhysicalNameConversionException.class, source::load);
    }

    @Test
    void ioFailureMessageContainsFormatAndPathAndKeepsTheCause() {
        Path file = tempDir.resolve("missing.csv");
        FileDictionarySource source = FileDictionarySource.of(file);

        PhysicalNameConversionException e = assertThrows(PhysicalNameConversionException.class, source::load);

        assertTrue(e.getMessage().contains("CSV形式"), e.getMessage());
        assertTrue(e.getMessage().contains(file.toString()), e.getMessage());
        assertInstanceOf(NoSuchFileException.class, e.getCause());
    }

    @Test
    void malformedContentErrorHasNoCause() throws IOException {
        Path file = tempDir.resolve("dict.csv");
        Files.write(file, "名,name\n".getBytes(Charset.forName("Shift_JIS")));

        PhysicalNameConversionException e = assertThrows(PhysicalNameConversionException.class,
                () -> FileDictionarySource.of(file).load());

        // 原因はメッセージで完結して伝わるため、例外の連鎖は付けない
        assertNull(e.getCause());
    }

    @Test
    void loadRejectsInvalidByteOnTheFirstLine() throws IOException {
        Path file = tempDir.resolve("dict.csv");
        // 0xFFはUTF-8のどの位置にも現れないバイト
        Files.write(file, concat(new byte[] {(byte) 0xFF}, ",invalid\n顧客,customer\n".getBytes(StandardCharsets.UTF_8)));

        PhysicalNameConversionException e = assertThrows(PhysicalNameConversionException.class,
                () -> FileDictionarySource.of(file).load());

        assertTrue(e.getMessage().contains("(1行目)"), e.getMessage());
    }

    @Test
    void loadReturnsEmptyListForFileWithOnlyByteOrderMark() throws IOException {
        Path file = tempDir.resolve("dict.csv");
        Files.write(file, new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        assertEquals(List.of(), FileDictionarySource.of(file).load());
    }

    @Test
    void loadReturnsEmptyListForEmptyFile() throws IOException {
        Path file = tempDir.resolve("dict.csv");
        Files.write(file, new byte[0]);

        assertEquals(List.of(), FileDictionarySource.of(file).load());
    }

    @Test
    void constructorUsesTheGivenFormatRegardlessOfExtension() throws IOException {
        Path file = tempDir.resolve("dict.txt");
        Files.writeString(file, "顧客\tcustomer\n", StandardCharsets.UTF_8);

        FileDictionarySource source = new FileDictionarySource(file, DictionaryFormat.TSV);

        assertEquals(DictionaryFormat.TSV, source.format());
        assertEquals(List.of(new DictionaryEntry("顧客", "customer")), source.load());
    }
}
