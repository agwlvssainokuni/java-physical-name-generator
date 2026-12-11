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

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "pnamegen.web.dictionary-files=src/test/resources/dictionary/sample.properties")
class ConvertFormControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void showsEmptyForm() throws Exception {
        mockMvc.perform(get("/convert"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("論理名")));
    }

    @Test
    void offersAllCaseStylesAsOptions() throws Exception {
        mockMvc.perform(get("/convert"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<option value=\"camelCase\" selected=\"selected\">camelCase</option>")))
                .andExpect(content().string(containsString("<option value=\"KEBAB-CASE\">KEBAB-CASE</option>")));
    }

    @Test
    void convertsAndDisplaysResult() throws Exception {
        mockMvc.perform(post("/convert").with(csrf())
                        .param("inputText", "顧客名")
                        .param("caseToken", "snake_case")
                        .param("delimiter", ","))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("顧客名,customer_name")));
    }

    @Test
    void convertsEmptyInputTextToEmptyResultWithoutError() throws Exception {
        // 入力が空の場合はエラーとせず、変換結果を空とする(変換対象の行がない)
        mockMvc.perform(post("/convert").with(csrf())
                        .param("inputText", "")
                        .param("caseToken", "camelCase")
                        .param("delimiter", ","))
                .andExpect(status().isOk())
                .andExpect(model().attribute("form", hasProperty("errorMessage", nullValue())))
                .andExpect(model().attribute("form", hasProperty("resultText", is(""))))
                .andExpect(content().string(not(containsString("class=\"error-message\""))));
    }

    @Test
    void showsErrorForInvalidCaseToken() throws Exception {
        mockMvc.perform(post("/convert").with(csrf())
                        .param("inputText", "顧客名")
                        .param("caseToken", "not-a-case")
                        .param("delimiter", ","))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("不正なケーススタイルです")));
    }

    @Test
    void downloadsResultAsAttachment() throws Exception {
        mockMvc.perform(post("/convert/download").with(csrf())
                        .param("inputText", "顧客名")
                        .param("caseToken", "camelCase")
                        .param("delimiter", "\t"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(content().string("顧客名\tcustomerName"));
    }

    @Test
    void downloadJoinsLinesWithLfRegardlessOfServerOs() throws Exception {
        mockMvc.perform(post("/convert/download").with(csrf())
                        .param("inputText", "顧客名\r\n検索")
                        .param("caseToken", "camelCase")
                        .param("delimiter", "\t"))
                .andExpect(status().isOk())
                .andExpect(content().string("顧客名\tcustomerName\n検索\tkensaku"));
    }

    @Test
    void acceptsInputTextOfExactlyTheMaximumLength() throws Exception {
        mockMvc.perform(post("/convert").with(csrf())
                        .param("inputText", "a".repeat(ConvertFormModel.MAX_INPUT_TEXT_LENGTH))
                        .param("caseToken", "camelCase")
                        .param("delimiter", ","))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("文字以内で入力してください"))));
    }

    @Test
    void bodySizeLimitOfJsonApiDoesNotApplyToTheForm() throws Exception {
        // JSON API向けのボディの上限(64KB)を超えるフォーム送信も受け付ける
        String inputText = "a".repeat((int) RequestBodySizeLimitFilter.MAX_BODY_BYTES + 1024);
        mockMvc.perform(post("/convert").with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .content("caseToken=camelCase&delimiter=%2C&inputText=" + inputText))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("," + inputText)));
    }

    @Test
    void keepsInputAndShowsErrorWhenValidationFails() throws Exception {
        mockMvc.perform(post("/convert").with(csrf())
                        .param("inputText", "入力内容を保持")
                        .param("caseToken", "not-a-case")
                        .param("delimiter", ","))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("入力内容を保持")))
                .andExpect(content().string(containsString("class=\"error-message\"")));
    }

    @Test
    void showsErrorForBlankCaseToken() throws Exception {
        mockMvc.perform(post("/convert").with(csrf())
                        .param("inputText", "顧客名")
                        .param("caseToken", "")
                        .param("delimiter", ","))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ケーススタイルを指定してください")));
    }

    @Test
    void downloadShowsFormWithErrorForBlankCaseToken() throws Exception {
        mockMvc.perform(post("/convert/download").with(csrf())
                        .param("inputText", "顧客名")
                        .param("caseToken", "")
                        .param("delimiter", ","))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Content-Disposition"))
                .andExpect(content().string(containsString("ケーススタイルを指定してください")))
                .andExpect(content().string(containsString("顧客名")));
    }

    @Test
    void showsErrorForTooLongInputText() throws Exception {
        mockMvc.perform(post("/convert").with(csrf())
                        .param("inputText", "a".repeat(ConvertFormModel.MAX_INPUT_TEXT_LENGTH + 1))
                        .param("caseToken", "camelCase")
                        .param("delimiter", ","))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("論理名は全体で100000文字以内で入力してください")));
    }

    @Test
    void downloadShowsFormWithErrorForTooLongInputText() throws Exception {
        mockMvc.perform(post("/convert/download").with(csrf())
                        .param("inputText", "a".repeat(ConvertFormModel.MAX_INPUT_TEXT_LENGTH + 1))
                        .param("caseToken", "camelCase")
                        .param("delimiter", ","))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Content-Disposition"))
                .andExpect(content().string(containsString("論理名は全体で100000文字以内で入力してください")));
    }

    @Test
    void downloadShowsFormWithErrorForInvalidCaseToken() throws Exception {
        // 入力内容を保持したフォーム画面にエラーを表示する(選択肢も表示される)
        mockMvc.perform(post("/convert/download").with(csrf())
                        .param("inputText", "入力内容を保持")
                        .param("caseToken", "not-a-case")
                        .param("delimiter", "\t"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Content-Disposition"))
                .andExpect(content().string(containsString("不正なケーススタイルです")))
                .andExpect(content().string(containsString("入力内容を保持")))
                .andExpect(content().string(containsString("<option value=\"KEBAB-CASE\">KEBAB-CASE</option>")));
    }
}
