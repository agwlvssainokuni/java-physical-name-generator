package cherry.pnamegen.core.dictionary;

/**
 * 辞書の1エントリ。
 *
 * @param sourceTerm 見出し語(日本語または英数字)
 * @param targetTerm 対応する英語表記。単一の英単語、またはスペース区切りの複数語フレーズ
 * @param priority   複数候補時の優先順位。値が小さいほど優先度が高い
 */
public record DictionaryEntry(String sourceTerm, String targetTerm, int priority) {
}
