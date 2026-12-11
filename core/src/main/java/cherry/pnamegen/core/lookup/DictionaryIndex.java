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
import cherry.pnamegen.core.text.Characters;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 正規化した見出し語をキーとするTrie(トライ木)による、最長一致検索の内部実装。
 * 大文字小文字・全角半角を区別しない正規化比較を行う({@code Dictionary}の内部実装であり非公開)。
 */
class DictionaryIndex {

    private final Node root = new Node();

    private DictionaryIndex() {
    }

    static DictionaryIndex build(List<DictionaryEntry> entries) {
        DictionaryIndex index = new DictionaryIndex();
        for (DictionaryEntry entry : entries) {
            index.insert(entry);
        }
        return index;
    }

    private void insert(DictionaryEntry entry) {
        Node node = root;
        String term = entry.sourceTerm();
        for (int i = 0; i < term.length(); i++) {
            char normalized = normalize(term.charAt(i));
            node = node.children.computeIfAbsent(normalized, c -> new Node());
        }
        // 先に登録されたエントリを優先する(後から来た重複は無視する)
        if (node.entry == null) {
            node.entry = entry;
        }
    }

    Optional<DictionaryEntry> longestMatch(String text, int fromIndex) {
        Node node = root;
        @Nullable DictionaryEntry lastMatch = null;
        int i = fromIndex;
        int length = text.length();
        while (i < length) {
            char normalized = normalize(text.charAt(i));
            Node next = node.children.get(normalized);
            if (next == null) {
                break;
            }
            node = next;
            i++;
            if (node.entry != null) {
                lastMatch = node.entry;
            }
        }
        return Optional.ofNullable(lastMatch);
    }

    private static char normalize(char c) {
        return Character.toLowerCase(Characters.toHalfWidth(c));
    }

    private static class Node {
        private final Map<Character, Node> children = new HashMap<>();
        private @Nullable DictionaryEntry entry;
    }
}
