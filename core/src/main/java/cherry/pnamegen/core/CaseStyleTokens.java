package cherry.pnamegen.core;

import java.util.Optional;

/**
 * 要件定義書の表記に合わせたケーススタイルの文字列表現(例: {@code "camelCase"})と
 * {@link CaseStyle}との相互変換ユーティリティ。
 */
public class CaseStyleTokens {

    private CaseStyleTokens() {
    }

    /**
     * ケーススタイルのトークン文字列を{@link CaseStyle}に解決する。
     *
     * @return 解決できた場合はその{@link CaseStyle}、不正なトークンの場合は空
     */
    public static Optional<CaseStyle> resolve(String token) {
        return switch (token) {
            case "camelCase" -> Optional.of(CaseStyle.LOWER_CAMEL_CASE);
            case "CamelCase" -> Optional.of(CaseStyle.UPPER_CAMEL_CASE);
            case "snake_case" -> Optional.of(CaseStyle.SNAKE_CASE);
            case "SNAKE_CASE" -> Optional.of(CaseStyle.SCREAMING_SNAKE_CASE);
            case "kebab-case" -> Optional.of(CaseStyle.KEBAB_CASE);
            case "KEBAB-CASE" -> Optional.of(CaseStyle.SCREAMING_KEBAB_CASE);
            default -> Optional.empty();
        };
    }
}
