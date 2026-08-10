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

package cherry.pnamegen.core.format;

import cherry.pnamegen.core.CaseStyle;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 英単語列を指定ケーススタイルの物理名文字列に整形する。
 */
public class CaseFormatter {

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
