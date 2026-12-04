package com.example.todo.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TodoListIntegrationTest {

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

    @AfterEach
    void clearRows() {
        todos.deleteAll();
        users.deleteAll();
    }

    // 두 사용자의 TODO가 섞이지 않고 각 목록이 ID 오름차순의 id·title 객체로 반환되는지 확인한다.
    @Test
    void listsOnlyOwnTodosInIdOrder() throws Exception {
        String aliceToken = signupAndLogin("alice");
        String bobToken = signupAndLogin("bob");
        long aliceFirst = createTodo(aliceToken, "첫 번째");
        long bobTodo = createTodo(bobToken, "다른 사용자");
        long aliceSecond = createTodo(aliceToken, "두 번째");

        JsonNode aliceList = listTodos(aliceToken);
        assertThat(aliceList.isArray()).isTrue();
        assertThat(aliceList.size()).isEqualTo(2);
        assertTodo(aliceList.get(0), aliceFirst, "첫 번째");
        assertTodo(aliceList.get(1), aliceSecond, "두 번째");
        assertThat(aliceList.get(0).get("id").asLong()).isLessThan(aliceList.get(1).get("id").asLong());

        JsonNode bobList = listTodos(bobToken);
        assertThat(bobList.isArray()).isTrue();
        assertThat(bobList.size()).isEqualTo(1);
        assertTodo(bobList.get(0), bobTodo, "다른 사용자");
    }

    // TODO가 없는 사용자는 다른 사용자에게 TODO가 있어도 빈 배열을 받는다.
    @Test
    void returnsEmptyArrayWhenUserHasNoTodos() throws Exception {
        String aliceToken = signupAndLogin("alice");
        String bobToken = signupAndLogin("bob");
        createTodo(aliceToken, "앨리스의 할 일");

        JsonNode bobList = listTodos(bobToken);
        assertThat(bobList.isArray()).isTrue();
        assertThat(bobList.size()).isZero();
    }

    // 토큰 없이 목록을 조회하면 message가 있는 JSON 401을 반환한다.
    @Test
    void rejectsListWithoutToken() throws Exception {
        mvc.perform(get("/todos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
    }

    private String signupAndLogin(String username) throws Exception {
        mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"secret-password\"}"))
                .andExpect(status().isCreated());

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

    private JsonNode listTodos(String token) throws Exception {
        String response = mvc.perform(get("/todos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response);
    }

    private void assertTodo(JsonNode todo, long id, String title) {
        assertThat(todo.size()).isEqualTo(2);
        assertThat(todo.get("id").asLong()).isEqualTo(id);
        assertThat(todo.get("title").asText()).isEqualTo(title);
    }

    private record TodoTitle(String title) {
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-list-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
