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

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * ケーススタイルのトークン({@link cherry.pnamegen.core.CaseStyle#token()}、例: {@code "camelCase"})として
 * 有効な文字列であることを表す制約。未入力({@code null}・空文字列・空白のみ)は有効とみなす
 * (必須性は{@code @NotBlank}等で別途指定する。両方を付けた場合、未入力には必須チェックのメッセージのみが報告される)。
 */
@Documented
@Constraint(validatedBy = CaseStyleTokenValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface CaseStyleToken {

    /** 既定のメッセージ。実際のメッセージは{@link CaseStyleTokenValidator}が指定可能なトークンの一覧を添えて組み立てる。 */
    String message() default "不正なケーススタイルです";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
