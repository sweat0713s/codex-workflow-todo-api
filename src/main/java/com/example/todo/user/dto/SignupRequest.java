package com.example.todo.user.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;

public record SignupRequest(
        @NotBlank @JsonDeserialize(using = StrictStringDeserializer.class) String username,
        @NotBlank @JsonDeserialize(using = StrictStringDeserializer.class) String password) {
}
