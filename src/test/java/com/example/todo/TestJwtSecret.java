package com.example.todo;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class TestJwtSecret {

    public static final String BASE64 = Base64.getEncoder().encodeToString(
            "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    private TestJwtSecret() {
    }
}
