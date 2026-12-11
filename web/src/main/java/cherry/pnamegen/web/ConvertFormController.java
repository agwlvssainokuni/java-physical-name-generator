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
import cherry.pnamegen.core.PhysicalNameConverter;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * WEB UIフォーム画面({@code /convert})を提供する。GET/POSTと、ステートレスな
 * ダウンロード専用エンドポイント({@code POST /convert/download})を担う(BR-web-5〜BR-web-7)。
 */
@Controller
public class ConvertFormController {

    private final PhysicalNameConverter converter;

    public ConvertFormController(PhysicalNameConverter converter) {
        this.converter = converter;
    }

    /**
     * フォームのケーススタイル選択肢(トークン文字列の一覧)。
     */
    @ModelAttribute("caseTokens")
    public List<String> caseTokens() {
        return Arrays.stream(CaseStyle.values()).map(CaseStyle::token).toList();
    }

    @GetMapping("/convert")
    public String showForm(Model model) {
        model.addAttribute("form", new ConvertFormModel());
        return "convert";
    }

    @PostMapping("/convert")
    public String handleSubmit(@Valid @ModelAttribute("form") ConvertFormModel form, BindingResult bindingResult,
                               Model model) {
        if (bindingResult.hasErrors()) {
            // 入力検証エラーは画面上にメッセージとして表示する(フォームの入力内容は保持する)
            form.setErrorMessage(bindingResult.getAllErrors().getFirst().getDefaultMessage());
            form.setResultText(null);
        } else {
            form.setErrorMessage(null);
            form.setResultText(convertAll(form.getInputText(), resolveDelimiter(form.getDelimiter()),
                    caseStyleOf(form)));
        }
        model.addAttribute("form", form);
        return "convert";
    }

    /**
     * 入力検証エラーの場合は、{@code BindingResult}を受け取らないため、Springの既定の処理により400で応答する。
     */
    @PostMapping("/convert/download")
    public ResponseEntity<byte[]> download(@Valid @ModelAttribute("form") ConvertFormModel form) {
        String result = convertAll(form.getInputText(), resolveDelimiter(form.getDelimiter()), caseStyleOf(form));
        byte[] body = result.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"result.txt\"")
                .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                .body(body);
    }

    /**
     * 入力検証を通過したフォームのケーススタイル。
     */
    private static CaseStyle caseStyleOf(ConvertFormModel form) {
        return CaseStyle.fromToken(form.getCaseToken())
                .orElseThrow(() -> new IllegalStateException("検証されていないケーススタイルです: " + form.getCaseToken()));
    }

    String resolveDelimiter(String delimiter) {
        return (delimiter == null || delimiter.isEmpty()) ? "\t" : delimiter;
    }

    String convertAll(String inputText, String delimiter, CaseStyle style) {
        return converter.convertLines(inputText.lines(), style, delimiter)
                .collect(Collectors.joining(System.lineSeparator()));
    }
}
