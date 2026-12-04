package com.example.demo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "demo.greeting=你好")
@AutoConfigureMockMvc
class HelloControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getUsesDefaultNameAndConfiguredGreeting() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("你好, World!"));
    }

    @Test
    void getTrimsCustomName() throws Exception {
        mockMvc.perform(get("/api/hello").param("name", " Spring Boot "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("你好, Spring Boot!"));
    }

    @Test
    void postReadsJsonAndSupportsChinese() throws Exception {
        mockMvc.perform(post("/api/hello")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" 小明 "}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("你好, 小明!"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"name\":null}", "{\"name\":\"\"}", "{\"name\":\"   \"}", "{broken"})
    void postRejectsMissingBlankOrMalformedInput(String body) throws Exception {
        mockMvc.perform(post("/api/hello")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bothEndpointsRejectLongNames() throws Exception {
        String longName = "a".repeat(51);
        mockMvc.perform(get("/api/hello").param("name", longName))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/hello")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + longName + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getRejectsWhitespaceOnlyName() throws Exception {
        mockMvc.perform(get("/api/hello").param("name", "   "))
                .andExpect(status().isBadRequest());
    }
}
