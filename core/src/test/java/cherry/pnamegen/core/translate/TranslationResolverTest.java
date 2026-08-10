package cherry.pnamegen.core.translate;

import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.segment.Segment;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TranslationResolverTest {

    private final TranslationResolver resolver = new TranslationResolver(new RomajiConverter());

    @Test
    void splitsMultiWordTargetTermIntoSeparateWords() {
        Segment segment = new Segment("日時", Optional.of(new DictionaryEntry("日時", "date time", 0)), true);

        List<String> words = resolver.resolve(List.of(segment));

        assertEquals(List.of("date", "time"), words);
    }

    @Test
    void fallsBackToRomajiForUnmatchedJapaneseSegment() {
        Segment segment = new Segment("さとう", Optional.empty(), true);

        List<String> words = resolver.resolve(List.of(segment));

        assertEquals(List.of("satou"), words);
    }

    @Test
    void normalizesFullWidthAlphanumericPassthroughToHalfWidth() {
        Segment segment = new Segment("ＩＤ", Optional.empty(), false);

        List<String> words = resolver.resolve(List.of(segment));

        assertEquals(List.of("ID"), words);
    }
}
