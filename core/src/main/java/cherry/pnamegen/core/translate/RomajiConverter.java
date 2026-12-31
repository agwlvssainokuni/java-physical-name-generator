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
 * <li>ただし、ひらがなのみの文字列は形態素で分けず、表記どおりにローマ字にして1語とする(例: てがみ→tegami)。
 * 漢字を含まないひらがなの語は、語の一部が助詞・助動詞と誤って判定されやすいため。全体が助詞・助動詞のみ
 * (例: の)の場合は単語に含めない。</li>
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
     * 日本語文字列を分けた1つの単語。
     *
     * @param text   単語の表記(NFKC正規化後。例: 半角カタカナは全角カタカナになる)
     * @param romaji ローマ字(小文字)。読みを推定できない文字のみからなる単語(例: {@code 𠮷})では空文字列
     */
    public record Word(String text, String romaji) {
    }

    /**
     * 日本語文字列を単語に分け、各単語をヘボン式ローマ字に変換する。
     *
     * @param japaneseText 日本語文字列(ひらがな・カタカナ・漢字等)
     * @return 単語列。助詞・助動詞は含めない
     */
    public List<Word> toWords(String japaneseText) {
        // 半角カタカナ→全角カタカナ、互換漢字→統合漢字等の表記揺れを正規化してから形態素解析する
        String normalized = Normalizer.normalize(japaneseText, Normalizer.Form.NFKC);
        List<Token> tokens = tokenizer.tokenize(normalized);
        if (isHiraganaOnly(normalized)) {
            return hiraganaWords(normalized, tokens);
        }
        WordBuilder builder = new WordBuilder();
        for (Token token : tokens) {
            builder.accept(token);
        }
        return builder.finish();
    }

    /**
     * ひらがなのみの文字列を単語にする。漢字を含まないひらがなの語は、形態素解析で語の一部が助詞・助動詞と
     * 誤って判定されやすい(例: {@code てがみ}→{@code て}(助詞)+…、{@code ほんや}→{@code ほん}+{@code や}(助動詞))ため、
     * 形態素では分けず、表記どおりにローマ字にして1語とする。ただし、全体が助詞・助動詞のみからなる場合
     * (例: 辞書にヒットした語に挟まれた{@code の})は、従来どおり単語に含めない。
     */
    private static List<Word> hiraganaWords(String hiragana, List<Token> tokens) {
        if (tokens.stream().allMatch(RomajiConverter::isFunctionWord)) {
            return List.of();
        }
        return List.of(new Word(hiragana, KanaRomajiTable.toHepburn(Characters.toKatakana(hiragana))));
    }

    /** ひらがな(長音記号を含む)のみからなるか。 */
    private static boolean isHiraganaOnly(String text) {
        return !text.isEmpty() && text.codePoints().allMatch(
                c -> c == 'ー' || Character.UnicodeScript.of(c) == Character.UnicodeScript.HIRAGANA);
    }

    /** 助詞・助動詞(単語に含めない形態素)か。 */
    private static boolean isFunctionWord(Token token) {
        String pos1 = token.getPartOfSpeechLevel1();
        return pos1.equals("助詞") || pos1.equals("助動詞");
    }

    /**
     * 形態素の列から、単語の列を組み立てる。
     */
    private static class WordBuilder {

        private final List<Word> words = new ArrayList<>();
        /** 組み立て中の単語(組み立て中の単語がない場合は空)。 */
        private final Fragment current = new Fragment();
        /** 後続の語につなげる接頭詞。 */
        private final Fragment prefix = new Fragment();
        private boolean currentEndsWithNumber = false;

        void accept(Token token) {
            String pos1 = token.getPartOfSpeechLevel1();
            String pos2 = token.getPartOfSpeechLevel2();
            if (isFunctionWord(token)) {
                flush();
                return;
            }
            if (pos1.equals("接頭詞")) {
                flush();
                prefix.append(token);
                return;
            }
            boolean number = pos1.equals("名詞") && pos2.equals("数");
            boolean attachToCurrent = !current.isEmpty() && prefix.isEmpty()
                    && (pos2.equals("接尾") || (number && currentEndsWithNumber));
            if (!attachToCurrent) {
                flush();
                prefix.moveTo(current);
            }
            current.append(token);
            currentEndsWithNumber = number;
        }

        List<Word> finish() {
            flush();
            // 後続の語がない接頭詞は、それ自体を1語とする
            prefix.moveTo(current);
            flush();
            return words;
        }

        private void flush() {
            if (!current.isEmpty()) {
                words.add(current.toWord());
                current.clear();
            }
            currentEndsWithNumber = false;
        }
    }

    /**
     * 1つ以上の形態素をつなげた、単語またはその一部。表記とカタカナ読みを対で保持する。
     */
    private static class Fragment {

        private final StringBuilder text = new StringBuilder();
        private final StringBuilder reading = new StringBuilder();

        void append(Token token) {
            text.append(token.getSurface());
            reading.append(readingOf(token));
        }

        /** 内容を{@code destination}の末尾に移し、自身は空にする。 */
        void moveTo(Fragment destination) {
            destination.text.append(text);
            destination.reading.append(reading);
            clear();
        }

        boolean isEmpty() {
            return text.isEmpty();
        }

        void clear() {
            text.setLength(0);
            reading.setLength(0);
        }

        Word toWord() {
            return new Word(text.toString(), KanaRomajiTable.toHepburn(reading.toString()));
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
