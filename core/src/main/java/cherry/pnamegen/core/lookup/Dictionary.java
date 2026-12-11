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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 辞書エントリの集合。指定位置から始まる最長一致検索を提供する。
 * 正規化後の見出し語が重複する場合は、先に現れたエントリ(ソースの指定順、ソース内の並び順)を優先する。
 * イミュータブルであり、構築後に内容が変わることはない(リロードは{@link DictionaryHolder}が担う)。
 */
public class Dictionary {

    private static final Logger log = LoggerFactory.getLogger(Dictionary.class);

    private final DictionaryIndex index;

    public Dictionary(List<DictionarySource> sources) {
        List<DictionaryEntry> allEntries = new ArrayList<>();
        for (DictionarySource source : sources) {
            allEntries.addAll(source.load());
        }
        this.index = DictionaryIndex.build(allEntries);
        log.debug("辞書を構築しました。エントリ数={}", allEntries.size());
    }

    /**
     * 指定位置から始まる最長一致エントリを返す。
     *
     * @param text      検索対象の文字列
     * @param fromIndex 検索を開始する位置({@code 0}以上{@code text.length()}以下。{@code text.length()}の場合は空を返す)
     * @return 最長一致したエントリ(見つからない場合は空)
     * @throws IndexOutOfBoundsException {@code fromIndex}が範囲外の場合
     */
    public Optional<DictionaryEntry> longestMatch(String text, int fromIndex) {
        Objects.checkFromToIndex(fromIndex, text.length(), text.length());
        return index.longestMatch(text, fromIndex);
    }
}
