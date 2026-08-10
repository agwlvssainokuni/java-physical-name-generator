package cherry.pnamegen.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "pnamegen.web.dictionary-files=src/test/resources/dictionary/sample.properties")
class AdminReloadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void reloadsWithoutAuthenticationOrCsrfToken() throws Exception {
        mockMvc.perform(post("/admin/reload"))
                .andExpect(status().isOk());
    }
}
