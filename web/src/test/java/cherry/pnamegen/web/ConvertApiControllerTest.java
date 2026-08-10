package cherry.pnamegen.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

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
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void returns400ForInvalidCase() throws Exception {
        mockMvc.perform(post("/api/convert").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"input\":\"顧客名\",\"case\":\"bogus\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
