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

import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionarySource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DictionaryTest {

    private static DictionarySource fixed(List<DictionaryEntry> entries) {
        return () -> entries;
    }

    @Test
    void prefersLongestMatchOverShorterMatch() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("顧客", "customer"),
                new DictionaryEntry("顧客名", "customer name")))));

        Optional<DictionaryEntry> match = dictionary.longestMatch("顧客名", 0);

        assertTrue(match.isPresent());
        assertEquals("顧客名", match.get().sourceTerm());
    }

    @Test
    void matchingIsCaseAndWidthInsensitive() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("ID", "id")))));

        assertTrue(dictionary.longestMatch("id", 0).isPresent());
        assertTrue(dictionary.longestMatch("ID", 0).isPresent());
        assertTrue(dictionary.longestMatch("ＩＤ", 0).isPresent()); // 全角 "ID"
    }

    @Test
    void firstEntryByPriorityWinsOnDuplicateNormalizedKey() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("名", "name"),
                new DictionaryEntry("名", "title")))));

        Optional<DictionaryEntry> match = dictionary.longestMatch("名", 0);

        assertTrue(match.isPresent());
        assertEquals("name", match.get().targetTerm());
    }

    @Test
    void returnsEmptyWhenNoEntryMatches() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("顧客", "customer")))));

        assertTrue(dictionary.longestMatch("注文", 0).isEmpty());
    }

    @Test
    void combinesMultipleSourcesInGivenOrderForPriority() {
        Dictionary dictionary = new Dictionary(List.of(
                fixed(List.of(new DictionaryEntry("名", "title"))),
                fixed(List.of(new DictionaryEntry("名", "name")))));

        Optional<DictionaryEntry> match = dictionary.longestMatch("名", 0);

        assertTrue(match.isPresent());
        assertEquals("title", match.get().targetTerm());
    }

    @Test
    void returnsEmptyWhenThereAreNoSources() {
        Dictionary dictionary = new Dictionary(List.of());

        assertTrue(dictionary.longestMatch("顧客", 0).isEmpty());
    }

    @Test
    void normalizesSourceTermOnTheDictionarySideToo() {
        // 辞書側の見出し語が全角・大文字でも、正規化して照合する
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("ＩＤ", "id")))));

        Optional<DictionaryEntry> match = dictionary.longestMatch("id", 0);

        assertTrue(match.isPresent());
        assertEquals("ＩＤ", match.get().sourceTerm());
    }

    @Test
    void fullWidthSpaceInSourceTermMatchesHalfWidthSpace() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("顧客\u3000名", "customer name")))));

        assertTrue(dictionary.longestMatch("顧客 名", 0).isPresent());
    }

    @Test
    void returnsEmptyWhenTextIsOnlyAPrefixOfAnEntry() {
        // 「顧客」は「顧客名」の途中までしか一致せず、「顧客」自体のエントリはない
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(
                new DictionaryEntry("顧客名", "customer name")))));

        assertTrue(dictionary.longestMatch("顧客", 0).isEmpty());
        assertTrue(dictionary.longestMatch("顧客番号", 0).isEmpty());
    }

    @Test
    void searchingFromTheEndOfTextFindsNothing() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(new DictionaryEntry("顧客", "customer")))));

        assertTrue(dictionary.longestMatch("顧客", 2).isEmpty());
    }

    @Test
    void rejectsSearchPositionOutOfRange() {
        Dictionary dictionary = new Dictionary(List.of(fixed(List.of(new DictionaryEntry("顧客", "customer")))));

        assertThrows(IndexOutOfBoundsException.class, () -> dictionary.longestMatch("顧客", -1));
        assertThrows(IndexOutOfBoundsException.class, () -> dictionary.longestMatch("顧客", 3));
    }
}
