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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Spring Securityの設定({@link SecurityConfig}、{@link PnamegenWebApplication})を検証する。
 * 認証は行わず、HTTPセキュリティヘッダの付与とCSRF保護(JSON API・Actuatorは対象外)のみを行う。
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "pnamegen.web.dictionary-files=src/test/resources/dictionary/sample.properties")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext context;

    @Test
    void addsSecurityHeaders() throws Exception {
        mockMvc.perform(get("/convert"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", "default-src 'self'"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"));
    }

    @Test
    void addsHstsHeaderOnlyOverHttps() throws Exception {
        mockMvc.perform(get("/convert").secure(true))
                .andExpect(header().string("Strict-Transport-Security", containsString("max-age=31536000")))
                .andExpect(header().string("Strict-Transport-Security", containsString("includeSubDomains")));
        mockMvc.perform(get("/convert"))
                .andExpect(header().doesNotExist("Strict-Transport-Security"));
    }

    @Test
    void pageHasNoInlineStyleBlockedByCsp() throws Exception {
        // CSP(default-src 'self')ではインラインのスタイルが適用されないため、スタイルは外部のCSSで定義する
        mockMvc.perform(get("/convert"))
                .andExpect(content().string(not(containsString("style="))))
                .andExpect(content().string(not(containsString("<style"))))
                .andExpect(content().string(containsString("href=\"/css/theme.css\"")))
                .andExpect(content().string(containsString("href=\"/css/convert.css\"")));
    }

    @Test
    void servesStylesheetWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/css/convert.css"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/css"))
                .andExpect(content().string(containsString(".error-message")));
        // デザイントークン(CSS変数)の定義
        mockMvc.perform(get("/css/theme.css"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/css"))
                .andExpect(content().string(containsString("--color-primary")));
    }

    @Test
    void rejectsFormSubmissionWithoutCsrfToken() throws Exception {
        mockMvc.perform(post("/convert")
                        .param("inputText", "顧客名")
                        .param("caseToken", "camelCase"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsDownloadSubmissionWithoutCsrfToken() throws Exception {
        mockMvc.perform(post("/convert/download")
                        .param("inputText", "顧客名")
                        .param("caseToken", "camelCase"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsLegacyAdminReloadWithoutCsrfToken() throws Exception {
        // CSRF対象外は/api/**と/actuator/**のみであり、それ以外のパスはCSRFトークンなしでは403となる
        mockMvc.perform(post("/admin/reload"))
                .andExpect(status().isForbidden());
    }

    @Test
    void acceptsJsonApiRequestWithoutCsrfToken() throws Exception {
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":\"顧客名\",\"case\":\"camelCase\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void legacyAdminReloadEndpointDoesNotExist() throws Exception {
        // CSRFトークンを付けて送り、CSRF保護による拒否(403)ではなくエンドポイントの不在(404)を確かめる
        mockMvc.perform(post("/admin/reload").with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void doesNotConfigureUserDetailsService() {
        // 認証を行わないため、パスワードを自動生成する利用者情報の自動構成は除外している
        assertTrue(context.getBeansOfType(UserDetailsService.class).isEmpty());
    }
}
