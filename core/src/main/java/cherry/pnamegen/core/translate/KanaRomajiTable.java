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

import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * カタカナ文字列をヘボン式ローマ字に変換するための対応表とアルゴリズム。
 * <p>
 * 撥音「ン」は常に{@code n}とする。ヘボン式では、母音・ヤ行の前の「ン」をアポストロフィで区別する
 * (例: 金融→kin'yuu)が、識別子に使えない記号のため付けない。そのため、「ン」の後に母音・ヤ行が続く場合は
 * 読みが曖昧になる(例: 金融→kinyuu、千円→senen)ことを仕様として許容する。
 * 同様に、長音は母音を重ねて表し(例: コード→koodo)、マクロン等の記号は用いない。
 */
class KanaRomajiTable {

    private KanaRomajiTable() {
    }

    private static final Map<String, String> DIGRAPHS = new LinkedHashMap<>();
    private static final Map<String, String> MONOGRAPHS = new LinkedHashMap<>();

    static {
        put(DIGRAPHS, "キャ", "kya"); put(DIGRAPHS, "キュ", "kyu"); put(DIGRAPHS, "キョ", "kyo");
        put(DIGRAPHS, "シャ", "sha"); put(DIGRAPHS, "シュ", "shu"); put(DIGRAPHS, "ショ", "sho");
        put(DIGRAPHS, "チャ", "cha"); put(DIGRAPHS, "チュ", "chu"); put(DIGRAPHS, "チョ", "cho");
        put(DIGRAPHS, "ニャ", "nya"); put(DIGRAPHS, "ニュ", "nyu"); put(DIGRAPHS, "ニョ", "nyo");
        put(DIGRAPHS, "ヒャ", "hya"); put(DIGRAPHS, "ヒュ", "hyu"); put(DIGRAPHS, "ヒョ", "hyo");
        put(DIGRAPHS, "ミャ", "mya"); put(DIGRAPHS, "ミュ", "myu"); put(DIGRAPHS, "ミョ", "myo");
        put(DIGRAPHS, "リャ", "rya"); put(DIGRAPHS, "リュ", "ryu"); put(DIGRAPHS, "リョ", "ryo");
        put(DIGRAPHS, "ギャ", "gya"); put(DIGRAPHS, "ギュ", "gyu"); put(DIGRAPHS, "ギョ", "gyo");
        put(DIGRAPHS, "ジャ", "ja");  put(DIGRAPHS, "ジュ", "ju");  put(DIGRAPHS, "ジョ", "jo");
        put(DIGRAPHS, "ビャ", "bya"); put(DIGRAPHS, "ビュ", "byu"); put(DIGRAPHS, "ビョ", "byo");
        put(DIGRAPHS, "ピャ", "pya"); put(DIGRAPHS, "ピュ", "pyu"); put(DIGRAPHS, "ピョ", "pyo");

        // 外来語音(小書きの母音字等との組み合わせ)
        put(DIGRAPHS, "ファ", "fa"); put(DIGRAPHS, "フィ", "fi"); put(DIGRAPHS, "フェ", "fe"); put(DIGRAPHS, "フォ", "fo"); put(DIGRAPHS, "フュ", "fyu");
        put(DIGRAPHS, "ティ", "ti"); put(DIGRAPHS, "ディ", "di"); put(DIGRAPHS, "テュ", "tyu"); put(DIGRAPHS, "デュ", "dyu");
        put(DIGRAPHS, "トゥ", "tu"); put(DIGRAPHS, "ドゥ", "du");
        put(DIGRAPHS, "ウィ", "wi"); put(DIGRAPHS, "ウェ", "we"); put(DIGRAPHS, "ウォ", "wo");
        put(DIGRAPHS, "ヴァ", "va"); put(DIGRAPHS, "ヴィ", "vi"); put(DIGRAPHS, "ヴェ", "ve"); put(DIGRAPHS, "ヴォ", "vo"); put(DIGRAPHS, "ヴュ", "vyu");
        put(DIGRAPHS, "シェ", "she"); put(DIGRAPHS, "ジェ", "je"); put(DIGRAPHS, "チェ", "che");
        put(DIGRAPHS, "ツァ", "tsa"); put(DIGRAPHS, "ツィ", "tsi"); put(DIGRAPHS, "ツェ", "tse"); put(DIGRAPHS, "ツォ", "tso");
        put(DIGRAPHS, "イェ", "ye");
        put(DIGRAPHS, "クァ", "kwa"); put(DIGRAPHS, "クィ", "kwi"); put(DIGRAPHS, "クェ", "kwe"); put(DIGRAPHS, "クォ", "kwo");
        put(DIGRAPHS, "グァ", "gwa");

        put(MONOGRAPHS, "ア", "a"); put(MONOGRAPHS, "イ", "i"); put(MONOGRAPHS, "ウ", "u"); put(MONOGRAPHS, "エ", "e"); put(MONOGRAPHS, "オ", "o");
        put(MONOGRAPHS, "カ", "ka"); put(MONOGRAPHS, "キ", "ki"); put(MONOGRAPHS, "ク", "ku"); put(MONOGRAPHS, "ケ", "ke"); put(MONOGRAPHS, "コ", "ko");
        put(MONOGRAPHS, "ガ", "ga"); put(MONOGRAPHS, "ギ", "gi"); put(MONOGRAPHS, "グ", "gu"); put(MONOGRAPHS, "ゲ", "ge"); put(MONOGRAPHS, "ゴ", "go");
        put(MONOGRAPHS, "サ", "sa"); put(MONOGRAPHS, "シ", "shi"); put(MONOGRAPHS, "ス", "su"); put(MONOGRAPHS, "セ", "se"); put(MONOGRAPHS, "ソ", "so");
        put(MONOGRAPHS, "ザ", "za"); put(MONOGRAPHS, "ジ", "ji"); put(MONOGRAPHS, "ズ", "zu"); put(MONOGRAPHS, "ゼ", "ze"); put(MONOGRAPHS, "ゾ", "zo");
        put(MONOGRAPHS, "タ", "ta"); put(MONOGRAPHS, "チ", "chi"); put(MONOGRAPHS, "ツ", "tsu"); put(MONOGRAPHS, "テ", "te"); put(MONOGRAPHS, "ト", "to");
        put(MONOGRAPHS, "ダ", "da"); put(MONOGRAPHS, "ヂ", "ji"); put(MONOGRAPHS, "ヅ", "zu"); put(MONOGRAPHS, "デ", "de"); put(MONOGRAPHS, "ド", "do");
        put(MONOGRAPHS, "ナ", "na"); put(MONOGRAPHS, "ニ", "ni"); put(MONOGRAPHS, "ヌ", "nu"); put(MONOGRAPHS, "ネ", "ne"); put(MONOGRAPHS, "ノ", "no");
        put(MONOGRAPHS, "ハ", "ha"); put(MONOGRAPHS, "ヒ", "hi"); put(MONOGRAPHS, "フ", "fu"); put(MONOGRAPHS, "ヘ", "he"); put(MONOGRAPHS, "ホ", "ho");
        put(MONOGRAPHS, "バ", "ba"); put(MONOGRAPHS, "ビ", "bi"); put(MONOGRAPHS, "ブ", "bu"); put(MONOGRAPHS, "ベ", "be"); put(MONOGRAPHS, "ボ", "bo");
        put(MONOGRAPHS, "パ", "pa"); put(MONOGRAPHS, "ピ", "pi"); put(MONOGRAPHS, "プ", "pu"); put(MONOGRAPHS, "ペ", "pe"); put(MONOGRAPHS, "ポ", "po");
        put(MONOGRAPHS, "マ", "ma"); put(MONOGRAPHS, "ミ", "mi"); put(MONOGRAPHS, "ム", "mu"); put(MONOGRAPHS, "メ", "me"); put(MONOGRAPHS, "モ", "mo");
        put(MONOGRAPHS, "ヤ", "ya"); put(MONOGRAPHS, "ユ", "yu"); put(MONOGRAPHS, "ヨ", "yo");
        put(MONOGRAPHS, "ラ", "ra"); put(MONOGRAPHS, "リ", "ri"); put(MONOGRAPHS, "ル", "ru"); put(MONOGRAPHS, "レ", "re"); put(MONOGRAPHS, "ロ", "ro");
        put(MONOGRAPHS, "ワ", "wa"); put(MONOGRAPHS, "ヲ", "o"); put(MONOGRAPHS, "ン", "n");
        put(MONOGRAPHS, "ヴ", "vu");
        put(MONOGRAPHS, "ヰ", "i"); put(MONOGRAPHS, "ヱ", "e");
        // 単独で現れた小書きの仮名(上記の組み合わせに該当しない場合)
        put(MONOGRAPHS, "ァ", "a"); put(MONOGRAPHS, "ィ", "i"); put(MONOGRAPHS, "ゥ", "u"); put(MONOGRAPHS, "ェ", "e"); put(MONOGRAPHS, "ォ", "o");
        put(MONOGRAPHS, "ャ", "ya"); put(MONOGRAPHS, "ュ", "yu"); put(MONOGRAPHS, "ョ", "yo"); put(MONOGRAPHS, "ヮ", "wa");
        put(MONOGRAPHS, "ヵ", "ka"); put(MONOGRAPHS, "ヶ", "ke");
    }

    private static void put(Map<String, String> map, String kana, String romaji) {
        map.put(kana, romaji);
    }

    /**
     * カタカナ表記の読みを、ヘボン式ローマ字に変換する。対応表にない文字(記号等)は読み飛ばす。
     */
    static String toHepburn(String katakana) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        int length = katakana.length();
        while (i < length) {
            char c = katakana.charAt(i);

            if (c == 'ッ') {
                // 促音は後続の子音を重ねる。ただし「チ」系(ch〜)の前ではヘボン式に従い「t」とする(例: マッチ→matchi)
                String next = lookupAhead(katakana, i + 1);
                if (next != null && !next.isEmpty() && !isVowel(next.charAt(0))) {
                    result.append(next.startsWith("ch") ? 't' : next.charAt(0));
                }
                i++;
                continue;
            }

            if (c == 'ー') {
                if (result.length() > 0 && isVowel(result.charAt(result.length() - 1))) {
                    result.append(result.charAt(result.length() - 1));
                }
                i++;
                continue;
            }

            if (i + 1 < length) {
                String digraph = DIGRAPHS.get(katakana.substring(i, i + 2));
                if (digraph != null) {
                    result.append(digraph);
                    i += 2;
                    continue;
                }
            }

            String mono = MONOGRAPHS.get(String.valueOf(c));
            if (mono != null) {
                result.append(mono);
            }
            i++;
        }
        return result.toString();
    }

    private static @Nullable String lookupAhead(String katakana, int index) {
        if (index >= katakana.length()) {
            return null;
        }
        if (index + 1 < katakana.length()) {
            String digraph = DIGRAPHS.get(katakana.substring(index, index + 2));
            if (digraph != null) {
                return digraph;
            }
        }
        return MONOGRAPHS.get(String.valueOf(katakana.charAt(index)));
    }

    private static boolean isVowel(char c) {
        return c == 'a' || c == 'i' || c == 'u' || c == 'e' || c == 'o';
    }
}
