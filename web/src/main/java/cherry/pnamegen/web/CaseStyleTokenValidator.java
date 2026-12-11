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

package cherry.pnamegen.web;

import cherry.pnamegen.core.CaseStyle;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * {@link CaseStyleToken}の検証ロジック。
 */
public class CaseStyleTokenValidator implements ConstraintValidator<CaseStyleToken, String> {

    /**
     * 違反時のメッセージ。指定可能なトークンの一覧を示す。
     * 入力値はメッセージに埋め込まない(メッセージテンプレートとして式言語が評価されるため、
     * 利用者の入力を含めると式言語インジェクションの危険がある)。
     */
    static final String MESSAGE = "不正なケーススタイルです("
            + Arrays.stream(CaseStyle.values()).map(CaseStyle::token).collect(Collectors.joining("/"))
            + "のいずれかを指定してください)";

    @Override
    public boolean isValid(@Nullable String value, ConstraintValidatorContext context) {
        // 未入力(null・空・空白のみ)は有効とし、必須チェック(@NotBlank)に委ねる。
        // これにより、未入力に対しては「必須項目です」のみが報告される
        if (value == null || value.isBlank() || CaseStyle.fromToken(value).isPresent()) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(MESSAGE).addConstraintViolation();
        return false;
    }
}
