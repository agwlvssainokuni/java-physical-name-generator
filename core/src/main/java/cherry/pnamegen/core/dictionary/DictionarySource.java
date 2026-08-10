package cherry.pnamegen.core.dictionary;

import java.util.List;

/**
 * 辞書エントリ群を読み込むための抽象。
 */
public interface DictionarySource {

    /**
     * 辞書エントリ群を読み込んで返す。
     *
     * @return 読み込んだ辞書エントリのリスト(読み込み順を保持する)
     */
    List<DictionaryEntry> load();
}
