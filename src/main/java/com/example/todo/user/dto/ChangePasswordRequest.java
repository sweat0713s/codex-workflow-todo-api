package com.example.todo.user.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(
        @NotBlank @JsonDeserialize(using = StrictStringDeserializer.class) String currentPassword,
        @NotBlank @JsonDeserialize(using = StrictStringDeserializer.class) String newPassword,
        @NotBlank @JsonDeserialize(using = StrictStringDeserializer.class) String confirmNewPassword) {
}
