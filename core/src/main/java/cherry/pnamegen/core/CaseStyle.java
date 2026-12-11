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
 * 生成する物理名のケーススタイル。各スタイルは、要件定義書の表記に合わせた文字列表現(トークン、
 * 例: {@code "camelCase"})を持ち、CLIオプション・WEBフォーム・JSON APIでの指定に用いられる。
 */
public enum CaseStyle {
    /** camelCase */
    LOWER_CAMEL_CASE("camelCase"),
    /** CamelCase(PascalCase) */
    UPPER_CAMEL_CASE("CamelCase"),
    /** snake_case */
    SNAKE_CASE("snake_case"),
    /** SNAKE_CASE(全大文字) */
    SCREAMING_SNAKE_CASE("SNAKE_CASE"),
    /** kebab-case */
    KEBAB_CASE("kebab-case"),
    /** KEBAB-CASE(全大文字) */
    SCREAMING_KEBAB_CASE("KEBAB-CASE");

    private final String token;

    CaseStyle(String token) {
        this.token = token;
    }

    /**
     * このケーススタイルのトークン文字列。
     */
    public String token() {
        return token;
    }

    /**
     * トークン文字列(大文字小文字を区別する)を{@link CaseStyle}に解決する。前後の空白は除去しない。
     *
     * @param token トークン文字列({@code null}は不可。パッケージが{@code @NullMarked}であり、NullAwayで検査される)
     * @return 解決できた場合はその{@link CaseStyle}、不正なトークンの場合は空
     */
    public static Optional<CaseStyle> fromToken(String token) {
        for (CaseStyle style : values()) {
            if (style.token.equals(token)) {
                return Optional.of(style);
            }
        }
        return Optional.empty();
    }
}
