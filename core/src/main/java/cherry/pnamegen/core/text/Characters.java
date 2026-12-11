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

package cherry.pnamegen.core.text;

import java.util.Set;

/**
 * 文字種の判定と文字表記の変換を行うユーティリティ。
 * 文字種の判定は、サロゲートペアで表される文字(CJK統合漢字拡張B以降等)も扱えるよう、コードポイント単位で行う。
 */
public class Characters {

    /** 全角ASCII(U+FF01〜U+FF5E)と半角ASCII(U+0021〜U+007E)とのコードポイント差。 */
    private static final int FULL_WIDTH_OFFSET = 0xFEE0;

    /** ひらがな(U+3041〜U+3096)とカタカナ(U+30A1〜U+30F6)とのコードポイント差。 */
    private static final int KATAKANA_OFFSET = 0x60;

    /** 日本語の文字とみなす用字(Unicode Script)。半角カタカナ・CJK統合漢字の拡張領域・互換漢字・「々」等を含む。 */
    private static final Set<Character.UnicodeScript> JAPANESE_SCRIPTS = Set.of(
            Character.UnicodeScript.HIRAGANA,
            Character.UnicodeScript.KATAKANA,
            Character.UnicodeScript.HAN);

    /**
     * 用字が{@link Character.UnicodeScript#COMMON}(ひらがな・カタカナ・漢字のいずれにも属さない)だが、
     * 日本語の語の一部として現れる文字。
     */
    private static final Set<Integer> JAPANESE_COMMON_CHARS = Set.of(
            (int) 'ー', // 長音記号
            (int) 'ｰ', // 半角長音記号
            (int) '゛', (int) '゜', // 濁点・半濁点
            (int) 'ﾞ', (int) 'ﾟ', // 半角濁点・半濁点
            (int) '〆'); // しめ

    private Characters() {
    }

    /**
     * 日本語の文字(ひらがな・カタカナ・漢字、およびそれらと共に用いられる長音記号等)かどうかを判定する。
     *
     * @param codePoint 判定対象のコードポイント
     */
    public static boolean isJapanese(int codePoint) {
        return JAPANESE_SCRIPTS.contains(Character.UnicodeScript.of(codePoint))
                || JAPANESE_COMMON_CHARS.contains(codePoint);
    }

    /**
     * 単語の区切りとなる文字(日本語の文字でも英数字でもない文字。空白・記号・中黒等)かどうかを判定する。
     *
     * @param codePoint 判定対象のコードポイント
     */
    public static boolean isWordSeparator(int codePoint) {
        return !isJapanese(codePoint) && !Character.isLetterOrDigit(codePoint);
    }

    /**
     * 全角ASCII文字(英数字・記号)と全角スペースを半角に変換する。それ以外の文字はそのまま返す。
     */
    public static char toHalfWidth(char c) {
        if (c >= '！' && c <= '～') {
            return (char) (c - FULL_WIDTH_OFFSET);
        }
        if (c == '　') {
            return ' ';
        }
        return c;
    }

    /**
     * 文字列中の全角ASCII文字(英数字・記号)と全角スペースを半角に変換する。
     */
    public static String toHalfWidth(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            sb.append(toHalfWidth(text.charAt(i)));
        }
        return sb.toString();
    }

    /**
     * 文字列中のひらがなをカタカナに変換する。それ以外の文字はそのまま返す。
     */
    public static String toKatakana(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            sb.append(c >= 'ぁ' && c <= 'ゖ' ? (char) (c + KATAKANA_OFFSET) : c);
        }
        return sb.toString();
    }
}
