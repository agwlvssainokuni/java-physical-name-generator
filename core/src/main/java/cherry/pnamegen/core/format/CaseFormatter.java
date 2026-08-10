package cherry.pnamegen.core.format;

import cherry.pnamegen.core.CaseStyle;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 英単語列を指定ケーススタイルの物理名文字列に整形する。
 */
public final class CaseFormatter {

    public String format(List<String> words, CaseStyle style) {
        if (words.isEmpty()) {
            return "";
        }
        List<String> lower = words.stream().map(w -> w.toLowerCase(Locale.ROOT)).toList();
        return switch (style) {
            case LOWER_CAMEL_CASE -> lowerCamel(lower);
            case UPPER_CAMEL_CASE -> upperCamel(lower);
            case SNAKE_CASE -> String.join("_", lower);
            case SCREAMING_SNAKE_CASE -> String.join("_", lower).toUpperCase(Locale.ROOT);
            case KEBAB_CASE -> String.join("-", lower);
            case SCREAMING_KEBAB_CASE -> String.join("-", lower).toUpperCase(Locale.ROOT);
        };
    }

    private static String lowerCamel(List<String> words) {
        StringBuilder sb = new StringBuilder(words.get(0));
        for (int i = 1; i < words.size(); i++) {
            sb.append(capitalize(words.get(i)));
        }
        return sb.toString();
    }

    private static String upperCamel(List<String> words) {
        return words.stream().map(CaseFormatter::capitalize).collect(Collectors.joining());
    }

    private static String capitalize(String word) {
        if (word.isEmpty()) {
            return word;
        }
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }
}
