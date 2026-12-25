package com.example.githubactions;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GithubActionsApplicationTests {
    @Autowired
    private MockMvc mvc;

    @Test
    void preservesTheOriginalGreeting() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/plain"))
                .andExpect(content().string("Hello World!"));
    }

    @Test
    void rendersTheSpanishGreetingInUtf8() throws Exception {
        mvc.perform(get("/").param("lang", "ES")).andExpect(status().isOk())
                .andExpect(content().encoding("UTF-8")).andExpect(content().string("¡Hola mundo!"));
    }

    @Test
    void rejectsUnsupportedCodesAndWrites() throws Exception {
        mvc.perform(get("/").param("lang", "unknown")).andExpect(status().isBadRequest())
                .andExpect(content().string("Use lang=en or lang=es"));
        mvc.perform(post("/")).andExpect(status().isMethodNotAllowed());
    }
}
