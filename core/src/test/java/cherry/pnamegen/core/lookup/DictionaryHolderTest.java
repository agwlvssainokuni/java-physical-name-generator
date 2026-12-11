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

package cherry.pnamegen.core.lookup;

import cherry.pnamegen.core.PhysicalNameConversionException;
import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionarySource;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DictionaryHolderTest {

    @Test
    void currentReturnsSameSnapshotUntilReloaded() {
        DictionarySource source = () -> List.of(new DictionaryEntry("顧客", "customer"));
        DictionaryHolder holder = new DictionaryHolder(List.of(source));

        Dictionary first = holder.current();
        Dictionary second = holder.current();

        assertSame(first, second);
    }

    @Test
    void reloadReplacesTheSnapshotWithANewInstance() {
        DictionarySource source = () -> List.of(new DictionaryEntry("顧客", "customer"));
        DictionaryHolder holder = new DictionaryHolder(List.of(source));
        Dictionary before = holder.current();

        holder.reload();
        Dictionary after = holder.current();

        assertNotSame(before, after);
        Optional<DictionaryEntry> match = after.longestMatch("顧客", 0);
        assertTrue(match.isPresent());
        assertEquals("customer", match.get().targetTerm());
    }

    @Test
    void reloadReflectsChangedSourceContent() {
        AtomicReference<List<DictionaryEntry>> entries =
                new AtomicReference<>(List.of(new DictionaryEntry("顧客", "customer")));
        DictionaryHolder holder = new DictionaryHolder(List.of(entries::get));

        entries.set(List.of(new DictionaryEntry("顧客", "client")));
        holder.reload();

        assertEquals("client", holder.current().longestMatch("顧客", 0).orElseThrow().targetTerm());
    }

    @Test
    void failedReloadKeepsThePreviousDictionary() {
        AtomicBoolean failing = new AtomicBoolean(false);
        DictionarySource source = () -> {
            if (failing.get()) {
                throw new PhysicalNameConversionException("読み込みに失敗しました");
            }
            return List.of(new DictionaryEntry("顧客", "customer"));
        };
        DictionaryHolder holder = new DictionaryHolder(List.of(source));
        Dictionary before = holder.current();

        failing.set(true);
        assertThrows(PhysicalNameConversionException.class, holder::reload);

        assertSame(before, holder.current());
        assertEquals("customer", holder.current().longestMatch("顧客", 0).orElseThrow().targetTerm());
    }

    @Test
    void changesToTheGivenSourceListDoNotAffectReload() {
        DictionarySource customer = () -> List.of(new DictionaryEntry("顧客", "customer"));
        DictionarySource order = () -> List.of(new DictionaryEntry("注文", "order"));
        List<DictionarySource> sources = new ArrayList<>(List.of(customer));
        DictionaryHolder holder = new DictionaryHolder(sources);

        // 生成後に渡したリストを変更しても、保持しているソースの一覧は変わらない
        sources.clear();
        sources.add(order);
        holder.reload();

        assertEquals("customer", holder.current().longestMatch("顧客", 0).orElseThrow().targetTerm());
        assertTrue(holder.current().longestMatch("注文", 0).isEmpty());
    }
}
