package cherry.pnamegen.core.dictionary;

import cherry.pnamegen.core.PhysicalNameConversionException;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DictionarySourcesTest {

    @Test
    void createsPropertiesDictionarySourceForPropertiesExtension() {
        DictionarySource source = DictionarySources.fromPath(Path.of("dict.properties"));
        assertInstanceOf(PropertiesDictionarySource.class, source);
    }

    @Test
    void createsCsvDictionarySourceForCsvExtension() {
        DictionarySource source = DictionarySources.fromPath(Path.of("dict.csv"));
        assertInstanceOf(CsvDictionarySource.class, source);
    }

    @Test
    void createsTsvDictionarySourceForTsvExtension() {
        DictionarySource source = DictionarySources.fromPath(Path.of("dict.tsv"));
        assertInstanceOf(TsvDictionarySource.class, source);
    }

    @Test
    void throwsForUnsupportedExtension() {
        assertThrows(PhysicalNameConversionException.class,
                () -> DictionarySources.fromPath(Path.of("dict.txt")));
    }
}
