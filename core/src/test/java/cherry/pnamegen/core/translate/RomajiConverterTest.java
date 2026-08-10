package cherry.pnamegen.core.translate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RomajiConverterTest {

    private final RomajiConverter converter = new RomajiConverter();

    @Test
    void convertsHiraganaToHepburnRomaji() {
        assertEquals("satou", converter.toRomaji("さとう"));
    }

    @Test
    void convertsKanjiViaEstimatedReading() {
        assertEquals("kensaku", converter.toRomaji("検索"));
    }

    @Test
    void convertsMultiKanjiWordViaEstimatedReading() {
        assertEquals("toukyouto", converter.toRomaji("東京都"));
    }
}
