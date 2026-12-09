package com.zapasok.utils;

import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class TestUtils {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private TestUtils() {
    }

    public static String toJson(Object value) {
        return JSON_MAPPER.writeValueAsString(value);
    }

    public static String readResource(String path) {
        try (InputStream stream = TestUtils.class.getClassLoader().getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalArgumentException("Test resource not found: " + path);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read test resource: " + path, ex);
        }
    }
}
