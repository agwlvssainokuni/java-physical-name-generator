package cherry.pnamegen.core.translate;

import cherry.pnamegen.core.PhysicalNameConversionException;
import com.atilika.kuromoji.ipadic.Token;
import com.atilika.kuromoji.ipadic.Tokenizer;

import java.util.List;

/**
 * 日本語文字列をヘボン式ローマ字に変換する。
 * ひらがな・カタカナは決定的に変換し、漢字は形態素解析(Kuromoji)による読み推定を経て変換する。
 */
public final class RomajiConverter {

    private final Tokenizer tokenizer;

    public RomajiConverter() {
        try {
            this.tokenizer = new Tokenizer();
        } catch (RuntimeException e) {
            throw new PhysicalNameConversionException("Kuromojiトークナイザの初期化に失敗しました", e);
        }
    }

    /**
     * 日本語文字列をヘボン式ローマ字に変換する。
     */
    public String toRomaji(String japaneseText) {
        StringBuilder katakanaReading = new StringBuilder();
        List<Token> tokens = tokenizer.tokenize(japaneseText);
        for (Token token : tokens) {
            String reading = token.getReading();
            if (reading == null || reading.equals("*")) {
                katakanaReading.append(toKatakana(token.getSurface()));
            } else {
                katakanaReading.append(reading);
            }
        }
        return KanaRomajiTable.toHepburn(katakanaReading.toString());
    }

    private static String toKatakana(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= 'ぁ' && c <= 'ゖ') {
                sb.append((char) (c + 0x60));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
