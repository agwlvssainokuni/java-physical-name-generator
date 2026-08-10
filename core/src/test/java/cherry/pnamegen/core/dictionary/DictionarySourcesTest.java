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
