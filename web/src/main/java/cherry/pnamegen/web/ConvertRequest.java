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
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON APIのリクエストボディ({@code POST /api/convert})。
 *
 * @param input     変換対象の論理名
 * @param caseToken ケーススタイルのトークン(JSON上のキーは{@code case})
 */
public record ConvertRequest(
        @NotBlank(message = "必須項目です")
        @Size(max = ConvertRequest.MAX_INPUT_LENGTH, message = "{max}文字以内で入力してください") String input,
        @JsonProperty("case") @NotBlank(message = "必須項目です") @CaseStyleToken String caseToken) {

    /** 論理名の最大文字数(形態素解析にかかる時間を抑えるための上限)。 */
    public static final int MAX_INPUT_LENGTH = 1000;

    /**
     * ケーススタイル。入力検証({@code @Valid})を通過した後に呼び出すこと。
     *
     * @throws IllegalStateException トークンが不正な場合(入力検証を経ずに呼び出した場合)
     */
    public CaseStyle caseStyle() {
        return CaseStyle.fromToken(caseToken)
                .orElseThrow(() -> new IllegalStateException("検証されていないケーススタイルです: " + caseToken));
    }
}
