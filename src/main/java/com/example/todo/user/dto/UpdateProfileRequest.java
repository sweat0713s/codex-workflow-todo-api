package com.example.todo.user.dto;

import com.fasterxml.jackson.databind.JsonNode;

public record UpdateProfileRequest(String currentPassword, String username) {

    public static UpdateProfileRequest from(JsonNode json) {
        if (json == null || !json.isObject()) {
            throw new IllegalArgumentException("요청 값을 확인해 주세요.");
        }

        JsonNode password = json.get("currentPassword");
        JsonNode username = json.get("username");
        if (password == null || !password.isTextual() || password.textValue().isBlank()
                || username == null || !username.isTextual()) {
            throw new IllegalArgumentException("요청 값을 확인해 주세요.");
        }

        String trimmedUsername = username.textValue().trim();
        if (trimmedUsername.isEmpty()) {
            throw new IllegalArgumentException("사용자명을 입력해 주세요.");
        }
        return new UpdateProfileRequest(password.textValue(), trimmedUsername);
    }
}
