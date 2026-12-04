package com.example.todo.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
import com.example.todo.todo.TodoRepository;
import com.example.todo.user.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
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
class TodoUpdateIntegrationTest {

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

    // 본인 TODO의 제목만 바꾸고 응답·DB에서 ID와 소유자가 유지되는지 확인한다.
    @Test
    void updatesOwnTodoWithoutChangingIdOrOwner() throws Exception {
        long aliceId = signup("alice");
        long bobId = signup("bob");
        String aliceToken = login("alice");
        String bobToken = login("bob");
        long aliceTodoId = createTodo(aliceToken, "원래 제목");
        long bobTodoId = createTodo(bobToken, "밥의 제목");

        String response = mvc.perform(put("/todos/{id}", aliceTodoId)
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  수정한 제목  \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(aliceTodoId))
                .andExpect(jsonPath("$.title").value("  수정한 제목  "))
                .andReturn().getResponse().getContentAsString();

        assertThat(objectMapper.readTree(response).size()).isEqualTo(2);
        assertTodoRow(aliceTodoId, aliceId, "  수정한 제목  ");
        assertTodoRow(bobTodoId, bobId, "밥의 제목");
    }

    // 제목 누락·빈 값·공백만 있는 값은 400으로 거부하고 원래 제목과 소유자를 보존한다.
    @Test
    void rejectsInvalidTitleWithoutChangingTodo() throws Exception {
        long aliceId = signup("alice");
        String token = login("alice");
        long todoId = createTodo(token, "원래 제목");

        for (String body : new String[]{"{}", "{\"title\":\"\"}", "{\"title\":\"   \"}"}) {
            mvc.perform(put("/todos/{id}", todoId)
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isString());
            assertTodoRow(todoId, aliceId, "원래 제목");
        }
    }

    // 없는 ID와 타인 소유 ID는 404로 처리하고 타인의 TODO는 바꾸지 않는다.
    @Test
    void rejectsMissingAndOtherUsersTodoWithoutChangingOriginal() throws Exception {
        long aliceId = signup("alice");
        long bobId = signup("bob");
        String aliceToken = login("alice");
        String bobToken = login("bob");
        long aliceTodoId = createTodo(aliceToken, "앨리스의 제목");
        long bobTodoId = createTodo(bobToken, "밥의 제목");

        for (long requestedId : new long[]{bobTodoId + 1000, bobTodoId}) {
            mvc.perform(put("/todos/{id}", requestedId)
                            .header("Authorization", "Bearer " + aliceToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"바꾸기 시도\"}"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").isString());
            assertTodoRow(aliceTodoId, aliceId, "앨리스의 제목");
            assertTodoRow(bobTodoId, bobId, "밥의 제목");
        }
    }

    // 토큰 없이 수정을 요청하면 401을 반환하고 원본은 유지한다.
    @Test
    void rejectsUpdateWithoutToken() throws Exception {
        long aliceId = signup("alice");
        long todoId = createTodo(login("alice"), "원래 제목");

        mvc.perform(put("/todos/{id}", todoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"바꾸기 시도\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());

        assertTodoRow(todoId, aliceId, "원래 제목");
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
        assertThat(jdbc.queryForObject("SELECT id FROM todos WHERE id = ?", Long.class, todoId))
                .isEqualTo(todoId);
        assertThat(jdbc.queryForObject("SELECT user_id FROM todos WHERE id = ?", Long.class, todoId))
                .isEqualTo(ownerId);
        assertThat(jdbc.queryForObject("SELECT title FROM todos WHERE id = ?", String.class, todoId))
                .isEqualTo(title);
    }

    private record TodoTitle(String title) {
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-update-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
