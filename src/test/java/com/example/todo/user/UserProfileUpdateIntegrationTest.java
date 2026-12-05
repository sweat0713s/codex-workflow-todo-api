package com.example.todo.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class UserProfileUpdateIntegrationTest {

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

    // 비밀번호 확인 후 사용자명을 변경하고 기존 토큰으로 새 정보를 조회한다.
    @Test
    void updatesUsernameAfterVerificationAndKeepsIdPasswordAndToken() throws Exception {
        long userId = signUp("alice", "secret-password");
        String token = login("alice", "secret-password");
        String passwordHash = users.findById(userId).orElseThrow().getPasswordHash();

        mvc.perform(post("/users/me/verify-password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"secret-password\"}"))
                .andExpect(status().isNoContent());

        String response = mvc.perform(put("/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"secret-password\",\"username\":\"  new-alice  \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value("new-alice"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        assertThat(objectMapper.readTree(response).size()).isEqualTo(2);

        mvc.perform(get("/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value("new-alice"));
        User updated = users.findById(userId).orElseThrow();
        assertThat(updated.getUsername()).isEqualTo("new-alice");
        assertThat(updated.getPasswordHash()).isEqualTo(passwordHash);
        assertThat(users.count()).isEqualTo(1);
    }

    // 사전 확인에 성공해도 수정 요청의 비밀번호·변경 필드가 잘못되면 원본을 유지한다.
    @Test
    void rejectsInvalidInputAndRechecksCurrentPassword() throws Exception {
        long userId = signUp("alice", "secret-password");
        String token = login("alice", "secret-password");
        String passwordHash = users.findById(userId).orElseThrow().getPasswordHash();
        mvc.perform(post("/users/me/verify-password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"secret-password\"}"))
                .andExpect(status().isNoContent());

        String[] invalidBodies = {
                "{\"currentPassword\":\"wrong\",\"username\":\"changed\"}",
                "{\"username\":\"changed\"}",
                "{\"currentPassword\":\"secret-password\"}",
                "{\"currentPassword\":\"secret-password\",\"username\":null}",
                "{\"currentPassword\":\"secret-password\",\"username\":\"   \"}"
        };
        for (String body : invalidBodies) {
            mvc.perform(put("/users/me")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isString());
        }

        User unchanged = users.findById(userId).orElseThrow();
        assertThat(unchanged.getUsername()).isEqualTo("alice");
        assertThat(unchanged.getPasswordHash()).isEqualTo(passwordHash);
    }

    // 자기 이름은 허용하고 다른 사용자의 이름으로 변경하려는 요청은 409로 거부한다.
    @Test
    void allowsOwnUsernameButRejectsAnotherUsersUsername() throws Exception {
        long userId = signUp("alice", "secret-password");
        String token = login("alice", "secret-password");
        signUp("bob", "other-password");

        mvc.perform(put("/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"secret-password\",\"username\":\"  alice  \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value("alice"));

        mvc.perform(put("/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"secret-password\",\"username\":\"bob\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isString());
        assertThat(users.findById(userId).orElseThrow().getUsername()).isEqualTo("alice");
        assertThat(users.findByUsername("bob")).isPresent();
    }

    // 토큰이 없거나 잘못된 경우 회원정보 수정은 401로 거부한다.
    @Test
    void rejectsMissingOrInvalidToken() throws Exception {
        String body = "{\"currentPassword\":\"secret-password\",\"username\":\"changed\"}";
        mvc.perform(put("/users/me").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
        mvc.perform(put("/users/me")
                        .header("Authorization", "Bearer invalid.token.value")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
    }

    private long signUp(String username, String password) throws Exception {
        String response = mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Credentials(username, password))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private String login(String username, String password) throws Exception {
        String response = mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Credentials(username, password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("access_token").asText();
    }

    private record Credentials(String username, String password) {
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-profile-update-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
