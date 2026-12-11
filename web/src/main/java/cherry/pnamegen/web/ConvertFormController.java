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
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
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
            form.setErrorMessage(firstErrorMessage(bindingResult));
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
     * 変換結果をファイルとしてダウンロードさせる。入力検証エラーの場合はファイルを返さず、
     * {@code POST /convert}と同じく、入力内容を保持したフォーム画面にエラーメッセージを表示する。
     */
    @PostMapping("/convert/download")
    public ResponseEntity<byte[]> download(@Valid @ModelAttribute("form") ConvertFormModel form,
                                           BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            // 戻り値の型(ファイル)ではフォーム画面を返せないため、例外ハンドラ(showFormWithError)で画面を返す
            throw new InvalidFormException(form, firstErrorMessage(bindingResult));
        }
        String result = convertAll(form.getInputText(), resolveDelimiter(form.getDelimiter()), caseStyleOf(form));
        byte[] body = result.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"result.txt\"")
                .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                .body(body);
    }

    /**
     * ダウンロード時の入力検証エラーを、フォーム画面にエラーメッセージとして表示する。
     */
    @ExceptionHandler(InvalidFormException.class)
    public String showFormWithError(InvalidFormException e, Model model) {
        ConvertFormModel form = e.form();
        form.setErrorMessage(e.getMessage());
        form.setResultText(null);
        model.addAttribute("form", form);
        // 例外ハンドラでは@ModelAttributeメソッドが呼ばれないため、選択肢を明示的に設定する
        model.addAttribute("caseTokens", caseTokens());
        return "convert";
    }

    private static String firstErrorMessage(BindingResult bindingResult) {
        return Objects.requireNonNullElse(bindingResult.getAllErrors().getFirst().getDefaultMessage(), "入力内容が不正です");
    }

    /**
     * フォームの入力検証エラー(ダウンロード時)。
     */
    static class InvalidFormException extends RuntimeException {

        private final transient ConvertFormModel form;

        InvalidFormException(ConvertFormModel form, String message) {
            super(message);
            this.form = form;
        }

        ConvertFormModel form() {
            return form;
        }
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

    /**
     * 入力の各行を変換し、改行(LF)で連結する。改行コードはサーバのOSに依存せずLFに固定する。
     */
    String convertAll(String inputText, String delimiter, CaseStyle style) {
        return converter.convertLines(inputText.lines(), style, delimiter)
                .collect(Collectors.joining("\n"));
    }
}
