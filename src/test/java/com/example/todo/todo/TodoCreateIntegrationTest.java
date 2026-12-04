package com.example.todo.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class TodoCreateIntegrationTest {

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

    // 가입·로그인한 사용자가 TODO를 만들면 201 응답과 DB 소유자가 토큰의 사용자와 일치한다.
    @Test
    void createsTodoForAuthenticatedUserOnly() throws Exception {
        long ownerId = signup("owner");
        long otherId = signup("other");
        String token = login("owner");

        String response = mvc.perform(post("/todos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  할 일  \"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("  할 일  "))
                .andReturn().getResponse().getContentAsString();

        JsonNode result = objectMapper.readTree(response);
        long todoId = result.get("id").asLong();
        assertThat(result.size()).isEqualTo(2);
        assertThat(todos.count()).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT user_id FROM todos WHERE id = ?", Long.class, todoId))
                .isEqualTo(ownerId)
                .isNotEqualTo(otherId);
        assertThat(jdbc.queryForObject("SELECT title FROM todos WHERE id = ?", String.class, todoId))
                .isEqualTo("  할 일  ");
    }

    // 제목 누락·빈 값·공백만 있는 값은 message가 있는 400으로 거부하고 저장하지 않는다.
    @Test
    void rejectsMissingOrBlankTitle() throws Exception {
        signup("owner");
        String token = login("owner");

        for (String body : new String[]{"{}", "{\"title\":null}", "{\"title\":\"\"}", "{\"title\":\"   \"}"}) {
            mvc.perform(post("/todos")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isString());
        }

        assertThat(todos.count()).isZero();
    }

    // 토큰 없이 TODO 생성을 요청하면 message가 있는 401을 받고 저장되지 않는다.
    @Test
    void rejectsCreateWithoutToken() throws Exception {
        mvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"할 일\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());

        assertThat(todos.count()).isZero();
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

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-create-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
