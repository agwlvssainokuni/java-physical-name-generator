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
import java.util.List;

/**
 * 日本語文字列をヘボン式ローマ字に変換する。
 * ひらがな・カタカナは決定的に変換し、漢字は形態素解析(Kuromoji)による読み推定を経て変換する。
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
     * 日本語文字列をヘボン式ローマ字に変換する。
     */
    public String toRomaji(String japaneseText) {
        StringBuilder katakanaReading = new StringBuilder();
        // 半角カタカナ→全角カタカナ、互換漢字→統合漢字等の表記揺れを正規化してから形態素解析する
        String normalized = Normalizer.normalize(japaneseText, Normalizer.Form.NFKC);
        List<Token> tokens = tokenizer.tokenize(normalized);
        for (Token token : tokens) {
            String reading = token.getReading();
            if (reading == null || reading.equals("*")) {
                katakanaReading.append(Characters.toKatakana(token.getSurface()));
            } else {
                katakanaReading.append(reading);
            }
        }
        return KanaRomajiTable.toHepburn(katakanaReading.toString());
    }
}
