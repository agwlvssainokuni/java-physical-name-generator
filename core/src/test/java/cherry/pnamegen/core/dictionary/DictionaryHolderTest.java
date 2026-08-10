package cherry.pnamegen.core.dictionary;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DictionaryHolderTest {

    @Test
    void currentReturnsSameSnapshotUntilReloaded() {
        DictionarySource source = () -> List.of(new DictionaryEntry("顧客", "customer", 0));
        DictionaryHolder holder = new DictionaryHolder(List.of(source));

        Dictionary first = holder.current();
        Dictionary second = holder.current();

        assertSame(first, second);
    }

    @Test
    void reloadReplacesTheSnapshotWithANewInstance() {
        DictionarySource source = () -> List.of(new DictionaryEntry("顧客", "customer", 0));
        DictionaryHolder holder = new DictionaryHolder(List.of(source));
        Dictionary before = holder.current();

        holder.reload();
        Dictionary after = holder.current();

        assertNotSame(before, after);
        Optional<DictionaryEntry> match = after.longestMatch("顧客", 0);
        assertTrue(match.isPresent());
        assertEquals("customer", match.get().targetTerm());
    }
}
