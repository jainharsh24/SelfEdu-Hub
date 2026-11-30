package com.harsh.mini_project;

import com.harsh.mini_project.config.GroqProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class MiniProjectApplicationTests {

    @Autowired
    private GroqProperties groqProperties;

    @Value("${youtube.api.key}")
    private String youtubeApiKey;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Test
    void contextLoads() {
        assertNotNull(groqProperties, "GroqProperties bean should be available");
        assertNotNull(groqProperties.getApiKey(), "Groq API key should be injected");
        assertFalse(groqProperties.getApiKey().isBlank(), "Groq API key should not be blank");

        assertNotNull(youtubeApiKey, "YouTube API key should be injected");
        assertFalse(youtubeApiKey.isBlank(), "YouTube API key should not be blank");

        assertNotNull(dbPassword, "Database password should be injected");
        assertFalse(dbPassword.isBlank(), "Database password should not be blank");
    }

}
