package com.harsh.mini_project.config;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvEntry;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads environment variables from the root .env file into Spring's Environment
 * before application properties are loaded.
 */
public class DotenvEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    public static final String PROPERTY_SOURCE_NAME = "dotenvProperties";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Dotenv dotenv = loadDotenv();
        if (dotenv == null) {
            return;
        }

        Map<String, Object> envMap = new HashMap<>();
        for (DotenvEntry entry : dotenv.entries()) {
            String key = entry.getKey();
            String value = entry.getValue();

            envMap.put(key, value);

            // Also set system property if not already set (e.g. from CLI or OS)
            if (System.getProperty(key) == null && System.getenv(key) == null) {
                System.setProperty(key, value);
            }
        }

        MutablePropertySources propertySources = environment.getPropertySources();
        if (!propertySources.contains(PROPERTY_SOURCE_NAME)) {
            propertySources.addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, envMap));
        }
    }

    public static Dotenv loadDotenv() {
        try {
            return Dotenv.configure()
                    .ignoreIfMissing()
                    .ignoreIfMalformed()
                    .load();
        } catch (Exception e) {
            String userDir = System.getProperty("user.dir");
            if (userDir != null && new File(userDir, ".env").exists()) {
                try {
                    return Dotenv.configure()
                            .directory(userDir)
                            .ignoreIfMissing()
                            .ignoreIfMalformed()
                            .load();
                } catch (Exception ignored) {
                }
            }
            return null;
        }
    }

    @Override
    public int getOrder() {
        // Run before ConfigDataEnvironmentPostProcessor so properties are available for interpolation
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
