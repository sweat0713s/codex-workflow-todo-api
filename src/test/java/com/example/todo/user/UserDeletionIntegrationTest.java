package com.example.todo.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
import com.example.todo.todo.TodoRepository;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class UserDeletionIntegrationTest {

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
    private TodoRepository todos;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ObjectMapper objectMapper;

    @AfterEach
    void clearData() {
        jdbc.execute("DROP TRIGGER IF EXISTS block_user_delete");
        todos.deleteAll();
        users.deleteAll();
    }

    // 탈퇴하면 본인 계정과 TODO만 삭제되고 기존 토큰은 즉시 거부된다.
    @Test
    void deletesOnlyAuthenticatedUserAndRejectsOldToken() throws Exception {
        long aliceId = signUp("alice", "password");
        long bobId = signUp("bob", "password");
        String aliceToken = login("alice", "password");
        String bobToken = login("bob", "password");
        long aliceTodoId = createTodo(aliceToken, "alice task");
        long bobTodoId = createTodo(bobToken, "bob task");

        var response = mvc.perform(delete("/users/me")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNoContent())
                .andReturn().getResponse();
        assertThat(response.getContentAsString()).isEmpty();

        assertThat(users.findById(aliceId)).isEmpty();
        assertThat(todos.findById(aliceTodoId)).isEmpty();
        assertThat(users.findById(bobId)).isPresent();
        assertThat(todos.findById(bobTodoId)).isPresent();
        assertThat(todos.findById(bobTodoId).orElseThrow().getUser().getId()).isEqualTo(bobId);

        mvc.perform(get("/users/me").header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
        mvc.perform(get("/users/me").header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bobId));
    }

    // 탈퇴 요청에서 토큰이 없거나 잘못되면 401과 message JSON을 반환한다.
    @Test
    void rejectsMissingOrInvalidToken() throws Exception {
        mvc.perform(delete("/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
        mvc.perform(delete("/users/me").header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
    }

    // 계정 삭제가 실패하면 앞서 실행한 본인 TODO 삭제도 롤백된다.
    @Test
    void rollsBackTodoDeletionWhenAccountDeletionFails() throws Exception {
        long userId = signUp("alice", "password");
        String token = login("alice", "password");
        long todoId = createTodo(token, "keep task");
        jdbc.execute("CREATE TRIGGER block_user_delete BEFORE DELETE ON users "
                + "BEGIN SELECT RAISE(ABORT, 'blocked by test'); END");

        Exception failure = assertThrows(Exception.class, () -> mvc.perform(delete("/users/me")
                .header("Authorization", "Bearer " + token)));
        assertThat(failure).hasStackTraceContaining("blocked by test");

        assertThat(users.findById(userId)).isPresent();
        assertThat(todos.findById(todoId)).isPresent();
        assertThat(todos.findById(todoId).orElseThrow().getTitle()).isEqualTo("keep task");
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

    private long createTodo(String token, String title) throws Exception {
        String response = mvc.perform(post("/todos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TodoBody(title))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private record Credentials(String username, String password) {
    }

    private record TodoBody(String title) {
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-user-deletion-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
