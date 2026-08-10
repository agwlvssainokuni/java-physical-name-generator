package cherry.pnamegen.cli;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DictionaryFileFormatTest {

    @Test
    void detectsPropertiesFormat() {
        assertEquals(Optional.of(DictionaryFileFormat.PROPERTIES),
                DictionaryFileFormat.fromPath(Path.of("dict.properties")));
    }

    @Test
    void detectsCsvFormat() {
        assertEquals(Optional.of(DictionaryFileFormat.CSV), DictionaryFileFormat.fromPath(Path.of("dict.csv")));
    }

    @Test
    void detectsTsvFormat() {
        assertEquals(Optional.of(DictionaryFileFormat.TSV), DictionaryFileFormat.fromPath(Path.of("dict.tsv")));
    }

    @Test
    void detectionIsCaseInsensitive() {
        assertEquals(Optional.of(DictionaryFileFormat.CSV), DictionaryFileFormat.fromPath(Path.of("dict.CSV")));
    }

    @Test
    void returnsEmptyForUnknownExtension() {
        assertTrue(DictionaryFileFormat.fromPath(Path.of("dict.txt")).isEmpty());
    }
}
