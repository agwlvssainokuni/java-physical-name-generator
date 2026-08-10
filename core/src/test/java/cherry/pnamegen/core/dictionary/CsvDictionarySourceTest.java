package cherry.pnamegen.core.dictionary;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvDictionarySourceTest {

    @Test
    void loadsEntriesInFileOrderIgnoringCommentsAndBlankLines() {
        String content = """
                # comment line
                顧客名,customer name

                価格,price
                """;
        CsvDictionarySource source = new CsvDictionarySource(
                () -> new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));

        List<DictionaryEntry> entries = source.load();

        assertEquals(2, entries.size());
        assertEquals(new DictionaryEntry("顧客名", "customer name", 0), entries.get(0));
        assertEquals(new DictionaryEntry("価格", "price", 1), entries.get(1));
    }
}
