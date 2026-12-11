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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "pnamegen.web.dictionary-files=src/test/resources/dictionary/sample.properties")
class ConvertApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void convertsSuccessfully() throws Exception {
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":\"顧客名\",\"case\":\"kebab-case\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.input").value("顧客名"))
                .andExpect(jsonPath("$.output").value("customer-name"));
    }

    @Test
    void returns400ForMissingInput() throws Exception {
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":\"\",\"case\":\"kebab-case\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("input: 必須項目です"));
    }

    @Test
    void returns400ForMissingInputKey() throws Exception {
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"case\":\"kebab-case\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("input: 必須項目です"));
    }

    @Test
    void returns405ForGetRequest() throws Exception {
        // POSTのみを受け付ける(405はコントローラの呼び出し前にSpring MVCが判定する)
        mockMvc.perform(get("/api/convert"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void returns400ForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("リクエストボディが不正です"));
    }

    @Test
    void returns400ForBlankInputWithItsJsonName() throws Exception {
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":\" \",\"case\":\"camelCase\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("input: 必須項目です"));
    }

    @Test
    void acceptsInputUpToTheMaximumLength() throws Exception {
        String input = "a".repeat(ConvertRequest.MAX_INPUT_LENGTH);
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":\"" + input + "\",\"case\":\"camelCase\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void returns400ForTooLongInput() throws Exception {
        String input = "a".repeat(ConvertRequest.MAX_INPUT_LENGTH + 1);
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":\"" + input + "\",\"case\":\"camelCase\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("input: 1000文字以内で入力してください"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    void returns400WithRequiredMessageForBlankCase(String caseToken) throws Exception {
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":\"顧客名\",\"case\":\"" + caseToken + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("case: 必須項目です"));
    }

    @Test
    void returns400ForInvalidCase() throws Exception {
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":\"顧客名\",\"case\":\"bogus\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("case: " + CaseStyleTokenValidator.MESSAGE));
    }

    @Test
    void returns400ForMissingCase() throws Exception {
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":\"顧客名\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("case: 必須項目です"));
    }
}
