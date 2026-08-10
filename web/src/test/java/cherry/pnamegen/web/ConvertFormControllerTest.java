package cherry.pnamegen.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
    void convertsAndDisplaysResult() throws Exception {
        mockMvc.perform(post("/convert").with(csrf())
                        .param("inputText", "顧客名")
                        .param("caseToken", "snake_case")
                        .param("delimiter", ","))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("顧客名,customer_name")));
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
}
