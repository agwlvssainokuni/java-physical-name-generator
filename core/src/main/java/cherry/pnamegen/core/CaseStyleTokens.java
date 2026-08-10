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
