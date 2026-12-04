package com.example.todo.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
import com.example.todo.todo.TodoRepository;
import com.example.todo.user.UserRepository;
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
class TodoDeleteIntegrationTest {

    private static final Path TEST_DATABASE = createTestDatabasePath();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + TEST_DATABASE);
        registry.add("JWT_SECRET", () -> TestJwtSecret.BASE64);
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TodoRepository todos;

    @Autowired
    private UserRepository users;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void clearRows() {
        todos.deleteAll();
        users.deleteAll();
    }

    // 본인 TODO를 삭제하면 빈 본문의 204를 받고 이후 단건 조회는 404이며 타인 TODO는 유지된다.
    @Test
    void deletesOnlyOwnTodo() throws Exception {
        signup("alice");
        long bobId = signup("bob");
        String aliceToken = login("alice");
        String bobToken = login("bob");
        long aliceTodoId = createTodo(aliceToken, "앨리스의 제목");
        long bobTodoId = createTodo(bobToken, "밥의 제목");

        String response = mvc.perform(delete("/todos/{id}", aliceTodoId)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNoContent())
                .andReturn().getResponse().getContentAsString();

        assertThat(response).isEmpty();
        assertThat(todos.existsById(aliceTodoId)).isFalse();
        mvc.perform(get("/todos/{id}", aliceTodoId)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isString());
        assertTodoRow(bobTodoId, bobId, "밥의 제목");
    }

    // 없는 ID와 타인 소유 ID는 같은 404로 거부하고 기존 TODO의 제목과 소유자를 보존한다.
    @Test
    void rejectsMissingAndOtherUsersTodoWithoutDeletingOriginal() throws Exception {
        long aliceId = signup("alice");
        long bobId = signup("bob");
        String aliceToken = login("alice");
        String bobToken = login("bob");
        long aliceTodoId = createTodo(aliceToken, "앨리스의 제목");
        long bobTodoId = createTodo(bobToken, "밥의 제목");

        String missingResponse = mvc.perform(delete("/todos/{id}", bobTodoId + 1000)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isString())
                .andReturn().getResponse().getContentAsString();

        String otherUsersResponse = mvc.perform(delete("/todos/{id}", bobTodoId)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isString())
                .andReturn().getResponse().getContentAsString();

        assertThat(objectMapper.readTree(otherUsersResponse))
                .isEqualTo(objectMapper.readTree(missingResponse));
        assertTodoRow(aliceTodoId, aliceId, "앨리스의 제목");
        assertTodoRow(bobTodoId, bobId, "밥의 제목");
    }

    // 토큰 없는 삭제 요청은 message JSON 401을 반환하며 TODO는 삭제되지 않는다.
    @Test
    void rejectsDeleteWithoutToken() throws Exception {
        long aliceId = signup("alice");
        long todoId = createTodo(login("alice"), "앨리스의 제목");

        mvc.perform(delete("/todos/{id}", todoId))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());

        assertTodoRow(todoId, aliceId, "앨리스의 제목");
    }

    private long signup(String username) throws Exception {
        String response = mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"secret-password\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private String login(String username) throws Exception {
        String response = mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"secret-password\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("access_token").asText();
    }

    private long createTodo(String token, String title) throws Exception {
        String response = mvc.perform(post("/todos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TodoTitle(title))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private void assertTodoRow(long todoId, long ownerId, String title) {
        assertThat(jdbc.queryForObject("SELECT user_id FROM todos WHERE id = ?", Long.class, todoId))
                .isEqualTo(ownerId);
        assertThat(jdbc.queryForObject("SELECT title FROM todos WHERE id = ?", String.class, todoId))
                .isEqualTo(title);
    }

    private record TodoTitle(String title) {
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-delete-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
