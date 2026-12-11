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
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link Dictionary#longestMatch}(Trieベース)を、全エントリを線形走査する素朴な実装(オラクル)と比較する
 * プロパティベーステスト(PBT-05: Oracle and Model-Based Testing)。
 */
class DictionaryPropertyTest {

    private static final List<DictionaryEntry> FIXED_ENTRIES = List.of(
            new DictionaryEntry("顧客", "customer"),
            new DictionaryEntry("顧客名", "customer name"),
            new DictionaryEntry("名", "name"),
            new DictionaryEntry("ID", "ID"),
            new DictionaryEntry("id", "identifier"));

    private final Dictionary dictionary = new Dictionary(List.of(() -> FIXED_ENTRIES));

    @Provide
    Arbitrary<String> textContainingKnownTerms() {
        Arbitrary<String> knownTerm = Arbitraries.of("顧客", "顧客名", "名", "ID", "id", "ｉｄ");
        Arbitrary<String> noise = Arbitraries.strings().withChars("検索機能ABC").ofMinLength(0).ofMaxLength(3);
        return Arbitraries.oneOf(knownTerm, noise).list().ofMinSize(1).ofMaxSize(4)
                .map(parts -> String.join("", parts));
    }

    @Property
    void matchesNaiveOracleImplementation(@ForAll("textContainingKnownTerms") String text) {
        for (int index = 0; index < text.length(); index++) {
            Optional<DictionaryEntry> actual = dictionary.longestMatch(text, index);
            Optional<DictionaryEntry> expected = naiveLongestMatch(text, index);
            assertEquals(expected.map(DictionaryEntry::targetTerm), actual.map(DictionaryEntry::targetTerm));
        }
    }

    private static Optional<DictionaryEntry> naiveLongestMatch(String text, int fromIndex) {
        List<DictionaryEntry> candidates = new ArrayList<>();
        for (DictionaryEntry entry : FIXED_ENTRIES) {
            String term = entry.sourceTerm();
            if (fromIndex + term.length() > text.length()) {
                continue;
            }
            String candidate = text.substring(fromIndex, fromIndex + term.length());
            if (normalize(candidate).equals(normalize(term))) {
                candidates.add(entry);
            }
        }
        // 最長のものを採用し、同じ長さ同士ではリスト上で先に現れたものを優先する
        Optional<DictionaryEntry> best = Optional.empty();
        for (DictionaryEntry candidate : candidates) {
            if (best.isEmpty() || candidate.sourceTerm().length() > best.get().sourceTerm().length()) {
                best = Optional.of(candidate);
            }
        }
        return best;
    }

    private static String normalize(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '！' && c <= '～') {
                c = (char) (c - 0xFEE0);
            } else if (c == '　') {
                c = ' ';
            }
            sb.append(c);
        }
        return sb.toString().toLowerCase(Locale.ROOT);
    }
}
