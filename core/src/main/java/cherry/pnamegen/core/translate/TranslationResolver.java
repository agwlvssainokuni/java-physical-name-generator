package cherry.pnamegen.core.translate;

import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.segment.Segment;

import java.util.ArrayList;
import java.util.List;

/**
 * {@link Segment}列を英単語列に変換する。辞書ヒットしたSegmentはその英訳を、辞書にない日本語の
 * Segmentは{@link RomajiConverter}によるローマ字を、辞書にない英数字のSegmentは半角に正規化した
 * うえでそのままを、それぞれ単語として採用する。
 */
public final class TranslationResolver {

    private final RomajiConverter romajiConverter;

    public TranslationResolver(RomajiConverter romajiConverter) {
        this.romajiConverter = romajiConverter;
    }

    public List<String> resolve(List<Segment> segments) {
        List<String> words = new ArrayList<>();
        for (Segment segment : segments) {
            if (segment.matchedEntry().isPresent()) {
                DictionaryEntry entry = segment.matchedEntry().get();
                for (String word : entry.targetTerm().split(" ")) {
                    if (!word.isEmpty()) {
                        words.add(word);
                    }
                }
            } else if (segment.japanese()) {
                words.add(romajiConverter.toRomaji(segment.text()));
            } else {
                words.add(toHalfWidth(segment.text()));
            }
        }
        return words;
    }

    private static String toHalfWidth(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '！' && c <= '～') {
                sb.append((char) (c - 0xFEE0));
            } else if (c == '　') {
                sb.append(' ');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
