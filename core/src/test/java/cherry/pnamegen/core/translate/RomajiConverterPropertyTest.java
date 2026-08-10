package cherry.pnamegen.core.translate;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RomajiConverterPropertyTest {

    private final RomajiConverter converter = new RomajiConverter();

    @Provide
    Arbitrary<String> japaneseText() {
        return Arbitraries.strings()
                .withChars("あいうえおかきくけこさしすせそたちつてとなにぬねのはひふへほまみむめもやゆよらりるれろわをんカタカナ検索顧客名前")
                .ofMinLength(1).ofMaxLength(6);
    }

    @Property
    void outputContainsOnlyLowercaseAsciiLetters(@ForAll("japaneseText") String text) {
        String romaji = converter.toRomaji(text);
        assertTrue(romaji.matches("[a-z]*"));
    }
}
