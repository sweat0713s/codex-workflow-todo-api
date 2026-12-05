package com.example.todo.user.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;

public record VerifyPasswordRequest(
        @NotBlank @JsonDeserialize(using = StrictStringDeserializer.class) String password) {
}
