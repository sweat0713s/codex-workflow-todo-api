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
class TodoDetailIntegrationTest {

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

    // 본인 TODO 조회에는 id와 title만 포함한 200 응답을 반환한다.
    @Test
    void readsOwnTodo() throws Exception {
        String token = signupAndLogin("alice");
        long todoId = createTodo(token, "내 할 일");

        String response = mvc.perform(get("/todos/{id}", todoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todoId))
                .andExpect(jsonPath("$.title").value("내 할 일"))
                .andReturn().getResponse().getContentAsString();

        assertThat(objectMapper.readTree(response).size()).isEqualTo(2);
    }

    // 없는 ID와 타인 TODO ID는 같은 message JSON 404로 처리한다.
    @Test
    void hidesOtherUsersTodoLikeMissingTodo() throws Exception {
        String aliceToken = signupAndLogin("alice");
        String bobToken = signupAndLogin("bob");
        long bobTodoId = createTodo(bobToken, "밥의 할 일");

        String missingResponse = mvc.perform(get("/todos/{id}", bobTodoId + 1000)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isString())
                .andReturn().getResponse().getContentAsString();

        String otherUsersResponse = mvc.perform(get("/todos/{id}", bobTodoId)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isString())
                .andReturn().getResponse().getContentAsString();

        assertThat(objectMapper.readTree(otherUsersResponse))
                .isEqualTo(objectMapper.readTree(missingResponse));
    }

    // 토큰이 없으면 TODO 존재 여부를 확인하기 전에 401을 반환한다.
    @Test
    void rejectsRequestWithoutToken() throws Exception {
        mvc.perform(get("/todos/{id}", 1))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
    }

    // 숫자가 아닌 TODO ID는 입력 오류 400으로 처리한다.
    @Test
    void rejectsMalformedTodoId() throws Exception {
        String token = signupAndLogin("alice");

        mvc.perform(get("/todos/not-a-number")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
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

    private record TodoTitle(String title) {
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-detail-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
