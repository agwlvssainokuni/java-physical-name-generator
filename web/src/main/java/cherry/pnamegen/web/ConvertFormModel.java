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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/**
 * WEB UIフォームの入出力を保持するビューモデル。
 */
public class ConvertFormModel {

    /** 入力欄全体の最大文字数(形態素解析にかかる時間を抑えるための上限)。 */
    public static final int MAX_INPUT_TEXT_LENGTH = 100_000;

    @Size(max = MAX_INPUT_TEXT_LENGTH, message = "論理名は全体で{max}文字以内で入力してください")
    private String inputText = "";
    @NotBlank(message = "ケーススタイルを指定してください")
    @CaseStyleToken
    private String caseToken = CaseStyle.LOWER_CAMEL_CASE.token();
    private String delimiter = "";
    private @Nullable String resultText;
    private @Nullable String errorMessage;

    public String getInputText() {
        return inputText;
    }

    public void setInputText(String inputText) {
        this.inputText = inputText;
    }

    public String getCaseToken() {
        return caseToken;
    }

    public void setCaseToken(String caseToken) {
        this.caseToken = caseToken;
    }

    public String getDelimiter() {
        return delimiter;
    }

    public void setDelimiter(String delimiter) {
        this.delimiter = delimiter;
    }

    public @Nullable String getResultText() {
        return resultText;
    }

    public void setResultText(@Nullable String resultText) {
        this.resultText = resultText;
    }

    public @Nullable String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(@Nullable String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
