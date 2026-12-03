package com.example.todo.todo.dto;

import com.example.todo.user.dto.StrictStringDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;

public record TodoCreateRequest(
        @NotBlank @JsonDeserialize(using = StrictStringDeserializer.class) String title) {
}
