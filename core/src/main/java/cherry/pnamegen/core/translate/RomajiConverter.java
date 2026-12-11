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
import cherry.pnamegen.core.text.Characters;
import com.atilika.kuromoji.ipadic.Token;
import com.atilika.kuromoji.ipadic.Tokenizer;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

/**
 * 日本語文字列を、形態素解析(Kuromoji)に基づいて単語に分け、各単語をヘボン式ローマ字に変換する。
 * 漢字の読みは形態素解析による推定に依る。
 * <p>
 * 単語の分け方は次のとおり(物理名として自然な粒度にするため、形態素をそのまま単語とはしない)。
 * <ul>
 * <li>接頭詞は後続の語につなげる(例: 未処理→mishori)。</li>
 * <li>接尾辞(名詞・接尾)は先行する語につなげる(例: 取引先→torihikisaki)。</li>
 * <li>連続する数詞は1語にまとめる(例: 第十二→daijuuni)。</li>
 * <li>助詞・助動詞は単語に含めず、単語の区切りとして扱う(例: 商品の価格→shouhin, kakaku)。</li>
 * </ul>
 * <p>
 * Kuromojiトークナイザは初期化コスト(システム辞書の読み込み)が大きい一方、生成後は不変でスレッドセーフで
 * あるため、JVM内で1つのインスタンスを全{@link RomajiConverter}で共有する(初回利用時に遅延初期化する)。
 */
public class RomajiConverter {

    private final Tokenizer tokenizer;

    public RomajiConverter() {
        this.tokenizer = sharedTokenizer();
    }

    private static Tokenizer sharedTokenizer() {
        try {
            return SharedTokenizer.INSTANCE;
        } catch (LinkageError e) {
            // 初回はExceptionInInitializerError、以降はNoClassDefFoundErrorとして通知される
            throw new PhysicalNameConversionException("Kuromojiトークナイザの初期化に失敗しました", e);
        }
    }

    /** 初期化オンデマンド・ホルダー。クラス初期化の仕組みにより、遅延かつスレッドセーフに1度だけ生成する。 */
    private static class SharedTokenizer {
        private static final Tokenizer INSTANCE = new Tokenizer();
    }

    /**
     * 日本語文字列を単語に分け、各単語をヘボン式ローマ字に変換する。
     *
     * @param japaneseText 日本語文字列(ひらがな・カタカナ・漢字等)
     * @return ローマ字(小文字)の単語列。読みを推定できない文字のみからなる単語は含めない
     */
    public List<String> toRomajiWords(String japaneseText) {
        // 半角カタカナ→全角カタカナ、互換漢字→統合漢字等の表記揺れを正規化してから形態素解析する
        String normalized = Normalizer.normalize(japaneseText, Normalizer.Form.NFKC);
        WordBuilder builder = new WordBuilder();
        for (Token token : tokenizer.tokenize(normalized)) {
            builder.accept(token);
        }
        return builder.finish().stream()
                .map(KanaRomajiTable::toHepburn)
                .filter(romaji -> !romaji.isEmpty())
                .toList();
    }

    /**
     * 形態素の列から、単語ごとのカタカナ読みの列を組み立てる。
     */
    private static class WordBuilder {

        private final List<String> words = new ArrayList<>();
        /** 組み立て中の単語の読み(組み立て中の単語がない場合は空)。 */
        private final StringBuilder current = new StringBuilder();
        /** 後続の語につなげる接頭詞の読み。 */
        private final StringBuilder prefix = new StringBuilder();
        private boolean currentEndsWithNumber = false;

        void accept(Token token) {
            String pos1 = token.getPartOfSpeechLevel1();
            String pos2 = token.getPartOfSpeechLevel2();
            if (pos1.equals("助詞") || pos1.equals("助動詞")) {
                flush();
                return;
            }
            String reading = readingOf(token);
            if (pos1.equals("接頭詞")) {
                flush();
                prefix.append(reading);
                return;
            }
            boolean number = pos1.equals("名詞") && pos2.equals("数");
            boolean attachToCurrent = !current.isEmpty() && prefix.isEmpty()
                    && (pos2.equals("接尾") || (number && currentEndsWithNumber));
            if (!attachToCurrent) {
                flush();
                current.append(prefix);
                prefix.setLength(0);
            }
            current.append(reading);
            currentEndsWithNumber = number;
        }

        List<String> finish() {
            flush();
            if (!prefix.isEmpty()) {
                // 後続の語がない接頭詞は、それ自体を1語とする
                words.add(prefix.toString());
                prefix.setLength(0);
            }
            return words;
        }

        private void flush() {
            if (!current.isEmpty()) {
                words.add(current.toString());
                current.setLength(0);
            }
            currentEndsWithNumber = false;
        }

        private static String readingOf(Token token) {
            String reading = token.getReading();
            if (reading == null || reading.equals("*")) {
                // 辞書に読みがない語(未知語)は、表記をカタカナにしたものを読みとみなす
                return Characters.toKatakana(token.getSurface());
            }
            return reading;
        }
    }
}
