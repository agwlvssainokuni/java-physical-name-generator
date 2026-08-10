package cherry.pnamegen.core.segment;

import cherry.pnamegen.core.dictionary.DictionaryEntry;

import java.util.Optional;

/**
 * 入力文字列から分割された1つの部分。
 *
 * @param text         分割された部分文字列(元の表記のまま)
 * @param matchedEntry 辞書にヒットした場合のエントリ
 * @param japanese     {@code text}が日本語(漢字・ひらがな・カタカナ)かどうか
 */
public record Segment(String text, Optional<DictionaryEntry> matchedEntry, boolean japanese) {
}
