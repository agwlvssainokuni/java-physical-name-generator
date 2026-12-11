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

package cherry.pnamegen.core.translate;

import cherry.pnamegen.core.PhysicalNameConversionException;
import com.ibm.icu.text.Transliterator;
import org.jspecify.annotations.Nullable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 日本語以外の英数字の並び(全角英数字、アクセント付きのラテン文字、ギリシャ文字、キリル文字、ハングル等)を、
 * ASCII英数字の単語列に変換する。
 * <ul>
 * <li>全角英数字等の互換文字は、NFKC正規化により半角に揃える。</li>
 * <li>ギリシャ文字(古代の文字を含む)は、1文字を1単語として英字の名前に置き換える(例: {@code ΔT}→{@code delta},{@code T}、
 * {@code ϝ}→{@code digamma})。
 * 数式や物理量の記号として用いられることが多いため、翻字({@code Δ}→{@code D})ではなく名前とする。</li>
 * <li>それ以外のASCII以外の文字は、ICU4Jの翻字({@value #TRANSLITERATOR_ID})によりASCIIにする
 * (例: {@code café}→{@code cafe}、{@code Straße}→{@code Strasse}、{@code Москва}→{@code Moskva}、
 * {@code 한국}→{@code hangug})。</li>
 * <li>翻字後に残った英数字以外の文字は、単語の区切りとして扱う。ただし、翻字で生じる引用符(キリル文字の
 * 硬音記号・軟音記号等)は、単語を分断しないよう除去する(例: {@code Объём}→{@code Obem})。</li>
 * </ul>
 * <p>
 * ICU4Jの翻字器は初期化コストがあるため、ASCII以外の文字を変換する必要が生じた時点で1度だけ生成し、JVM内で共有する。
 */
public class AsciiTransliterator {

    static final String TRANSLITERATOR_ID = "Any-Latin; Latin-ASCII";

    private static final Pattern QUOTES = Pattern.compile("['\"]");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^A-Za-z0-9]+");

    /** ギリシャ文字(小文字、変種・終止形を含む)とその英字の名前。大文字は小文字にしてから引く。 */
    private static final Map<Character, String> GREEK_NAMES = Map.ofEntries(
            Map.entry('α', "alpha"), Map.entry('β', "beta"), Map.entry('γ', "gamma"), Map.entry('δ', "delta"),
            Map.entry('ε', "epsilon"), Map.entry('ζ', "zeta"), Map.entry('η', "eta"), Map.entry('θ', "theta"),
            Map.entry('ι', "iota"), Map.entry('κ', "kappa"), Map.entry('λ', "lambda"), Map.entry('μ', "mu"),
            Map.entry('ν', "nu"), Map.entry('ξ', "xi"), Map.entry('ο', "omicron"), Map.entry('π', "pi"),
            Map.entry('ρ', "rho"), Map.entry('σ', "sigma"), Map.entry('ς', "sigma"), Map.entry('τ', "tau"),
            Map.entry('υ', "upsilon"), Map.entry('φ', "phi"), Map.entry('χ', "chi"), Map.entry('ψ', "psi"),
            Map.entry('ω', "omega"),
            // 古代の文字(数詞としても用いられる)。変種(ϵ、ϕ、ϑ等)はNFKC正規化で基本形に揃うため表に含めない
            Map.entry('ϝ', "digamma"), Map.entry('ͷ', "digamma"), Map.entry('ϛ', "stigma"),
            Map.entry('ϙ', "koppa"), Map.entry('ϟ', "koppa"), Map.entry('ϡ', "sampi"), Map.entry('ͳ', "sampi"),
            Map.entry('ϻ', "san"), Map.entry('ϸ', "sho"), Map.entry('ͱ', "heta"));

    /**
     * 英数字の並びを、ASCII英数字の単語列に変換する。
     *
     * @param text 日本語以外の英数字の並び
     * @return ASCII英数字の単語列(空の単語は含めない)
     */
    public List<String> toAsciiWords(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFKC);
        List<String> words = new ArrayList<>();
        StringBuilder chunk = new StringBuilder();
        normalized.codePoints().forEach(codePoint -> {
            String greekName = greekNameOf(codePoint);
            if (greekName == null) {
                chunk.appendCodePoint(codePoint);
                return;
            }
            addChunk(chunk, words);
            words.add(greekName);
        });
        addChunk(chunk, words);
        return words;
    }

    private static void addChunk(StringBuilder chunk, List<String> words) {
        if (chunk.isEmpty()) {
            return;
        }
        String ascii = isAscii(chunk) ? chunk.toString() : transliterate(chunk.toString());
        for (String word : NON_ALPHANUMERIC.split(QUOTES.matcher(ascii).replaceAll(""), -1)) {
            if (!word.isEmpty()) {
                words.add(word);
            }
        }
        chunk.setLength(0);
    }

    /**
     * ギリシャ文字であれば、その英字の名前を返す。アクセント記号付き(例: {@code ά})は基本の文字として扱う。
     * 名前の対応表にない文字は、Unicodeの文字名から名前を作る(例: {@code ϳ}「GREEK LETTER YOT」→{@code yot})。
     * これにより、ギリシャ文字が翻字されずに黙って消えることはない。
     */
    private static @Nullable String greekNameOf(int codePoint) {
        if (Character.UnicodeScript.of(codePoint) != Character.UnicodeScript.GREEK || !Character.isLetter(codePoint)) {
            return null;
        }
        String base = Normalizer.normalize(Character.toString(codePoint), Normalizer.Form.NFD);
        char letter = Character.toLowerCase(base.charAt(0));
        String name = GREEK_NAMES.get(letter);
        return (name != null) ? name : nameFromUnicodeName(letter);
    }

    /**
     * Unicodeの文字名から、ギリシャ文字の英字の名前を作る(例: 「GREEK SMALL LETTER ARCHAIC KOPPA」→{@code archaickoppa})。
     */
    static String nameFromUnicodeName(int codePoint) {
        String unicodeName = Objects.requireNonNullElse(Character.getName(codePoint), "");
        String name = UNICODE_NAME_DECORATIONS.matcher(unicodeName).replaceAll("")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
        return name.isEmpty() ? "greek" : name;
    }

    /** Unicodeの文字名のうち、文字そのものの名前ではない部分(用字・大文字小文字・付加記号の別等)。 */
    private static final Pattern UNICODE_NAME_DECORATIONS =
            Pattern.compile("^GREEK |\\b(SMALL|CAPITAL|LETTER|SYMBOL)\\b| WITH .*$");

    private static boolean isAscii(CharSequence text) {
        return text.chars().allMatch(c -> c < 0x80);
    }

    private static String transliterate(String text) {
        Transliterator transliterator = sharedTransliterator();
        // Transliteratorのスレッドセーフ性は保証されていないため、排他して用いる
        synchronized (transliterator) {
            return transliterator.transliterate(text);
        }
    }

    private static Transliterator sharedTransliterator() {
        try {
            return SharedTransliterator.INSTANCE;
        } catch (LinkageError e) {
            // 初回はExceptionInInitializerError、以降はNoClassDefFoundErrorとして通知される
            throw new PhysicalNameConversionException("ICU4Jの翻字器の初期化に失敗しました", e);
        }
    }

    /** 初期化オンデマンド・ホルダー。クラス初期化の仕組みにより、遅延かつスレッドセーフに1度だけ生成する。 */
    private static class SharedTransliterator {
        private static final Transliterator INSTANCE = Transliterator.getInstance(TRANSLITERATOR_ID);
    }
}
