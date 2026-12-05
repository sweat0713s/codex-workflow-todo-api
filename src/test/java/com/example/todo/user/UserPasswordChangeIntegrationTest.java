package com.example.todo.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Date;
import javax.crypto.spec.SecretKeySpec;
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
class UserPasswordChangeIntegrationTest {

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

    // 비밀번호 변경 후 새 값으로만 로그인되고 변경 전 JWT의 만료 시각과 인증 효력은 유지된다.
    @Test
    void changesPasswordAndKeepsOriginalTokenValidUntilItsExpiration() throws Exception {
        long userId = signUp("alice", "old-password");
        String token = login("alice", "old-password");
        Date originalExpiration = expirationOf(token);
        String oldHash = users.findById(userId).orElseThrow().getPasswordHash();

        var response = mvc.perform(put("/users/me/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changeBody("old-password", " new-password ", " new-password ")))
                .andExpect(status().isNoContent())
                .andReturn().getResponse();
        assertThat(response.getContentAsString()).isEmpty();
        assertThat(response.getHeader("Authorization")).isNull();
        assertThat(response.getHeader("Set-Cookie")).isNull();

        String newHash = users.findById(userId).orElseThrow().getPasswordHash();
        assertThat(newHash).isNotEqualTo(oldHash);
        assertThat(newHash).isNotEqualTo(" new-password ");

        mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("alice", "old-password")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
        login("alice", " new-password ");
        mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("alice", "new-password")))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value("alice"));
        assertThat(expirationOf(token)).isEqualTo(originalExpiration);
    }

    // 잘못된 현재 비밀번호·확인값·필수 입력은 400이며 기존 해시는 유지된다.
    @Test
    void rejectsInvalidPasswordChangeWithoutChangingHash() throws Exception {
        long userId = signUp("alice", "old-password");
        String token = login("alice", "old-password");
        String originalHash = users.findById(userId).orElseThrow().getPasswordHash();
        String[] invalidBodies = {
                changeBody("wrong", "new-password", "new-password"),
                changeBody("old-password", "new-password", "different"),
                "{\"newPassword\":\"new-password\",\"confirmNewPassword\":\"new-password\"}",
                changeBody("", "new-password", "new-password"),
                changeBody("   ", "new-password", "new-password"),
                "{\"currentPassword\":\"old-password\",\"confirmNewPassword\":\"new-password\"}",
                changeBody("old-password", "", ""),
                changeBody("old-password", "   ", "   "),
                "{\"currentPassword\":\"old-password\",\"newPassword\":\"new-password\"}",
                changeBody("old-password", "new-password", ""),
                changeBody("old-password", "new-password", "   ")
        };

        for (String body : invalidBodies) {
            mvc.perform(put("/users/me/password")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isString());
            assertThat(users.findById(userId).orElseThrow().getPasswordHash()).isEqualTo(originalHash);
        }
        login("alice", "old-password");
    }

    // 토큰 누락 또는 잘못된 토큰은 비밀번호 변경 전에 401로 거부한다.
    @Test
    void rejectsMissingOrInvalidToken() throws Exception {
        String body = changeBody("old-password", "new-password", "new-password");
        mvc.perform(put("/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
        mvc.perform(put("/users/me/password")
                        .header("Authorization", "Bearer invalid.token.value")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
    }

    private long signUp(String username, String password) throws Exception {
        String response = mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials(username, password)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private String login(String username, String password) throws Exception {
        String response = mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials(username, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("access_token").asText();
    }

    private String credentials(String username, String password) throws Exception {
        return objectMapper.writeValueAsString(new Credentials(username, password));
    }

    private String changeBody(String currentPassword, String newPassword, String confirmNewPassword) throws Exception {
        return objectMapper.writeValueAsString(new ChangeBody(currentPassword, newPassword, confirmNewPassword));
    }

    private Date expirationOf(String token) {
        return Jwts.parser()
                .verifyWith(new SecretKeySpec(Base64.getDecoder().decode(TestJwtSecret.BASE64), "HmacSHA256"))
                .build()
                .parseSignedClaims(token)
                .getPayload().getExpiration();
    }

    private record Credentials(String username, String password) {
    }

    private record ChangeBody(String currentPassword, String newPassword, String confirmNewPassword) {
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-password-change-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
