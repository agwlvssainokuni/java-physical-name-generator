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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DictionaryFormatTest {

    private static List<DictionaryEntry> parse(DictionaryFormat format, String content) throws IOException {
        return format.parse(new BufferedReader(new StringReader(content)));
    }

    @Test
    void propertiesLoadsEntriesInFileOrderIgnoringCommentsAndBlankLines() throws IOException {
        String content = """
                # comment line
                ! another comment line
                顧客=customer

                名:name
                """;

        assertEquals(List.of(
                new DictionaryEntry("顧客", "customer"),
                new DictionaryEntry("名", "name")), parse(DictionaryFormat.PROPERTIES, content));
    }

    @Test
    void propertiesSplitsAtTheFirstSeparatorOfEitherKind() throws IOException {
        assertEquals(List.of(
                new DictionaryEntry("時刻", "time:of=day"),
                new DictionaryEntry("比率", "ratio=a:b")), parse(DictionaryFormat.PROPERTIES, """
                時刻=time:of=day
                比率:ratio=a:b
                """));
    }

    @Test
    void csvLoadsEntriesInFileOrderIgnoringCommentsAndBlankLines() throws IOException {
        String content = """
                # comment line
                顧客名,customer name

                価格,price
                """;

        assertEquals(List.of(
                new DictionaryEntry("顧客名", "customer name"),
                new DictionaryEntry("価格", "price")), parse(DictionaryFormat.CSV, content));
    }

    @Test
    void tsvLoadsEntriesInFileOrderIgnoringCommentsAndBlankLines() throws IOException {
        String content = "# comment line\n顧客名\tcustomer name\n\n価格\tprice\n";

        assertEquals(List.of(
                new DictionaryEntry("顧客名", "customer name"),
                new DictionaryEntry("価格", "price")), parse(DictionaryFormat.TSV, content));
    }

    @Test
    void skipsLinesWithoutSeparatorOrWithEmptyTerms() throws IOException {
        String content = """
                区切りなし
                ,english only
                日本語のみ,
                顧客,customer
                """;

        assertEquals(List.of(new DictionaryEntry("顧客", "customer")), parse(DictionaryFormat.CSV, content));
    }

    @Test
    void propertiesSkipsLinesWithoutSeparatorOrWithEmptyTerms() throws IOException {
        String content = """
                区切りなし
                =english only
                日本語のみ=
                顧客=customer
                """;

        assertEquals(List.of(new DictionaryEntry("顧客", "customer")), parse(DictionaryFormat.PROPERTIES, content));
    }

    @Test
    void tsvSkipsLinesWithoutSeparatorOrWithEmptyTerms() throws IOException {
        // 前後の空白(タブを含む)を除去してから区切り文字を探すため、見出し語・英語表記の一方が空の行は区切りなしとなる
        String content = "区切りなし\n\tenglish only\n日本語のみ\t\n顧客\tcustomer\n";

        assertEquals(List.of(new DictionaryEntry("顧客", "customer")), parse(DictionaryFormat.TSV, content));
    }

    @Test
    void stripsWhitespaceAroundTerms() throws IOException {
        assertEquals(List.of(new DictionaryEntry("顧客", "customer name")),
                parse(DictionaryFormat.CSV, "  顧客 ,  customer name  \n"));
    }

    @Test
    void propertiesStripsWhitespaceAroundTerms() throws IOException {
        assertEquals(List.of(new DictionaryEntry("顧客", "customer name")),
                parse(DictionaryFormat.PROPERTIES, "  顧客 =  customer name  \n"));
    }

    @Test
    void tsvStripsWhitespaceAroundTerms() throws IOException {
        assertEquals(List.of(new DictionaryEntry("顧客", "customer name")),
                parse(DictionaryFormat.TSV, "  顧客 \t  customer name  \n"));
    }

    @Test
    void skipsCommentLineWithLeadingSpaces() throws IOException {
        // 行の前後の空白を除去してからコメント記号を判定する
        assertEquals(List.of(new DictionaryEntry("顧客", "customer")),
                parse(DictionaryFormat.CSV, "  # comment\n顧客,customer\n"));
        assertEquals(List.of(new DictionaryEntry("顧客", "customer")),
                parse(DictionaryFormat.PROPERTIES, "  ! comment\n顧客=customer\n"));
    }

    @Test
    void commentCharacterIsSpecificToTheFormat() throws IOException {
        // "!"はプロパティ形式でのみコメント扱いとなる
        assertEquals(List.of(new DictionaryEntry("!注意", "caution")), parse(DictionaryFormat.CSV, "!注意,caution\n"));
        assertEquals(List.of(), parse(DictionaryFormat.PROPERTIES, "!注意=caution\n"));
    }

    @ParameterizedTest
    @CsvSource({
            "dict.properties, PROPERTIES",
            "dict.csv, CSV",
            "dict.tsv, TSV",
            "DICT.CSV, CSV",
            "dir/dict.tsv, TSV",
    })
    void resolvesFormatFromFileExtension(String path, DictionaryFormat expected) {
        assertEquals(Optional.of(expected), DictionaryFormat.fromPath(Path.of(path)));
    }

    @Test
    void returnsEmptyForUnsupportedExtension() {
        assertEquals(Optional.empty(), DictionaryFormat.fromPath(Path.of("dict.txt")));
    }

    @Test
    void returnsEmptyForPathWithoutFileName() {
        // ルートパスはファイル名を持たない(getFileName()がnullを返す)
        assertEquals(Optional.empty(), DictionaryFormat.fromPath(Path.of("/")));
    }

    @ParameterizedTest
    @CsvSource({
            "PROPERTIES, プロパティ形式",
            "CSV, CSV形式",
            "TSV, TSV形式",
    })
    void displayNameDescribesTheFormat(DictionaryFormat format, String expected) {
        assertEquals(expected, format.displayName());
    }
}
