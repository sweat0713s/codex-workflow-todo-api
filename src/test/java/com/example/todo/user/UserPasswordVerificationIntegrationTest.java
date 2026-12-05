package com.example.todo.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class UserPasswordVerificationIntegrationTest {

    private static final Path TEST_DATABASE = createTestDatabasePath();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + TEST_DATABASE);
        registry.add("JWT_SECRET", () -> TestJwtSecret.BASE64);
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private ObjectMapper objectMapper;

    @AfterEach
    void clearUsers() {
        users.deleteAll();
    }

    // 가입·로그인 후 현재 비밀번호 확인은 빈 204를 반환하고 계정이나 인증 상태를 바꾸지 않는다.
    @Test
    void verifiesCurrentPasswordWithoutChangingUserOrIssuingApproval() throws Exception {
        String token = signUpAndLogin();
        User original = users.findByUsername("alice").orElseThrow();
        String originalHash = original.getPasswordHash();

        var response = mvc.perform(post("/users/me/verify-password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"secret-password\"}"))
                .andExpect(status().isNoContent())
                .andReturn().getResponse();

        assertThat(response.getContentAsString()).isEmpty();
        assertThat(response.getHeader("Authorization")).isNull();
        assertThat(response.getHeader("Set-Cookie")).isNull();
        assertThat(users.count()).isEqualTo(1);
        User unchanged = users.findByUsername("alice").orElseThrow();
        assertThat(unchanged.getId()).isEqualTo(original.getId());
        assertThat(unchanged.getPasswordHash()).isEqualTo(originalHash);
    }

    // 잘못된 현재 비밀번호와 누락·빈 값·공백 입력은 message가 있는 400으로 거부한다.
    @Test
    void rejectsWrongOrMissingPasswordWithoutChangingUser() throws Exception {
        String token = signUpAndLogin();
        String originalHash = users.findByUsername("alice").orElseThrow().getPasswordHash();
        String[] invalidBodies = {
                "{\"password\":\"wrong\"}",
                "{}",
                "{\"password\":\"\"}",
                "{\"password\":\"   \"}"
        };

        for (String body : invalidBodies) {
            mvc.perform(post("/users/me/verify-password")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isString());
        }
        assertThat(users.findByUsername("alice").orElseThrow().getPasswordHash()).isEqualTo(originalHash);
    }

    // 토큰 누락 또는 잘못된 토큰은 비밀번호 확인 전에 message가 있는 401로 거부한다.
    @Test
    void rejectsMissingOrInvalidToken() throws Exception {
        mvc.perform(post("/users/me/verify-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"secret-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());

        mvc.perform(post("/users/me/verify-password")
                        .header("Authorization", "Bearer invalid.token.value")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"secret-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
    }

    private String signUpAndLogin() throws Exception {
        mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret-password\"}"))
                .andExpect(status().isCreated());
        String loginResponse = mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret-password\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(loginResponse).get("access_token").asText();
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-password-verification-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
