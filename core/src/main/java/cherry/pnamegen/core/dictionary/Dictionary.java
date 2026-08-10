package cherry.pnamegen.core.dictionary;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 辞書エントリの集合。指定位置から始まる最長一致検索を提供する。
 * イミュータブルであり、構築後に内容が変わることはない(リロードは{@link DictionaryHolder}が担う)。
 */
public final class Dictionary {

    private static final Logger log = LoggerFactory.getLogger(Dictionary.class);

    private final DictionaryIndex index;

    public Dictionary(List<DictionarySource> sources) {
        List<DictionaryEntry> allEntries = new ArrayList<>();
        int priority = 0;
        for (DictionarySource source : sources) {
            for (DictionaryEntry entry : source.load()) {
                allEntries.add(new DictionaryEntry(entry.sourceTerm(), entry.targetTerm(), priority++));
            }
        }
        this.index = DictionaryIndex.build(allEntries);
        log.debug("辞書を構築しました。エントリ数={}", allEntries.size());
    }

    /**
     * 指定位置から始まる最長一致エントリを返す。
     *
     * @param text      検索対象の文字列
     * @param fromIndex 検索を開始する位置
     * @return 最長一致したエントリ(見つからない場合は空)
     */
    public Optional<DictionaryEntry> longestMatch(String text, int fromIndex) {
        return index.longestMatch(text, fromIndex);
    }
}
