package cherry.pnamegen.core.dictionary;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DictionaryTest {

    private static DictionarySource fixed(List<DictionaryEntry> entries) {
        return () -> entries;
    }

    @Test
    void prefersLongestMatchOverShorterMatch() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("顧客", "customer", 0),
                new DictionaryEntry("顧客名", "customer name", 1)))));

        Optional<DictionaryEntry> match = dictionary.longestMatch("顧客名", 0);

        assertTrue(match.isPresent());
        assertEquals("顧客名", match.get().sourceTerm());
    }

    @Test
    void matchingIsCaseAndWidthInsensitive() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("ID", "id", 0)))));

        assertTrue(dictionary.longestMatch("id", 0).isPresent());
        assertTrue(dictionary.longestMatch("ID", 0).isPresent());
        assertTrue(dictionary.longestMatch("ＩＤ", 0).isPresent()); // 全角 "ID"
    }

    @Test
    void firstEntryByPriorityWinsOnDuplicateNormalizedKey() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("名", "name", 0),
                new DictionaryEntry("名", "title", 1)))));

        Optional<DictionaryEntry> match = dictionary.longestMatch("名", 0);

        assertTrue(match.isPresent());
        assertEquals("name", match.get().targetTerm());
    }

    @Test
    void returnsEmptyWhenNoEntryMatches() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("顧客", "customer", 0)))));

        assertTrue(dictionary.longestMatch("注文", 0).isEmpty());
    }

    @Test
    void combinesMultipleSourcesInGivenOrderForPriority() {
        Dictionary dictionary = new Dictionary(List.of(
                fixed(List.of(new DictionaryEntry("名", "title", 0))),
                fixed(List.of(new DictionaryEntry("名", "name", 0)))));

        Optional<DictionaryEntry> match = dictionary.longestMatch("名", 0);

        assertTrue(match.isPresent());
        assertEquals("title", match.get().targetTerm());
    }
}
