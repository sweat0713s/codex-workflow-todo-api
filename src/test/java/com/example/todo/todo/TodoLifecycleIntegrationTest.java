package com.example.todo.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
class TodoLifecycleIntegrationTest {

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

    // 하나의 토큰으로 TODO 생성·목록 조회·수정·삭제를 순서대로 수행하고 각 단계의 저장 결과를 확인한다.
    @Test
    void createsListsUpdatesAndDeletesTodo() throws Exception {
        String signupResponse = mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret-password\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long userId = objectMapper.readTree(signupResponse).get("id").asLong();

        String loginResponse = mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret-password\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = objectMapper.readTree(loginResponse).get("access_token").asText();

        String createResponse = mvc.perform(post("/todos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"처음 제목\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("처음 제목"))
                .andReturn().getResponse().getContentAsString();
        long todoId = objectMapper.readTree(createResponse).get("id").asLong();
        assertTodoRow(todoId, userId, "처음 제목");

        String listResponse = mvc.perform(get("/todos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode list = objectMapper.readTree(listResponse);
        assertThat(list.size()).isEqualTo(1);
        assertThat(list.get(0).get("id").asLong()).isEqualTo(todoId);
        assertThat(list.get(0).get("title").asText()).isEqualTo("처음 제목");

        mvc.perform(put("/todos/{id}", todoId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"바뀐 제목\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todoId))
                .andExpect(jsonPath("$.title").value("바뀐 제목"));
        assertTodoRow(todoId, userId, "바뀐 제목");

        String deleteResponse = mvc.perform(delete("/todos/{id}", todoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent())
                .andReturn().getResponse().getContentAsString();
        assertThat(deleteResponse).isEmpty();
        assertThat(todos.existsById(todoId)).isFalse();
        mvc.perform(get("/todos/{id}", todoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    private void assertTodoRow(long todoId, long userId, String title) {
        assertThat(jdbc.queryForObject("SELECT user_id FROM todos WHERE id = ?", Long.class, todoId))
                .isEqualTo(userId);
        assertThat(jdbc.queryForObject("SELECT title FROM todos WHERE id = ?", String.class, todoId))
                .isEqualTo(title);
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-lifecycle-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
