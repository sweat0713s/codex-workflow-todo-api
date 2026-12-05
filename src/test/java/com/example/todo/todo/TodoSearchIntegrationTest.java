package com.example.todo.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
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
class TodoSearchIntegrationTest {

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

    // 인증된 사용자 소유 TODO만 검색하고 검색어 앞뒤 공백을 제거한 뒤 ID 오름차순으로 반환한다.
    @Test
    void searchesOnlyOwnTodosInIdOrderAfterTrimmingKeyword() throws Exception {
        String aliceToken = signupAndLogin("alice");
        String bobToken = signupAndLogin("bob");
        long first = createTodo(aliceToken, "한글 검색 첫 번째");
        createTodo(bobToken, "한글 검색 타인 항목");
        createTodo(aliceToken, "다른 제목");
        long second = createTodo(aliceToken, "두 번째 한글 검색");

        JsonNode result = search(aliceToken, "  한글 검색  ");

        assertThat(result.isArray()).isTrue();
        assertThat(result.size()).isEqualTo(2);
        assertTodo(result.get(0), first, "한글 검색 첫 번째");
        assertTodo(result.get(1), second, "두 번째 한글 검색");
        assertThat(result.get(0).get("id").asLong()).isLessThan(result.get(1).get("id").asLong());
    }

    // 실제 SQLite 검색에서 영문 대소문자를 구분하고 %와 _를 와일드카드가 아닌 문자로 취급한다.
    @Test
    void distinguishesCaseAndTreatsPercentAndUnderscoreLiterally() throws Exception {
        String token = signupAndLogin("alice");
        long upper = createTodo(token, "ABC title");
        createTodo(token, "abc title");
        long percent = createTodo(token, "50% complete");
        long underscore = createTodo(token, "one_two");
        createTodo(token, "oneXtwo");

        JsonNode caseResult = search(token, "ABC");
        assertThat(caseResult.size()).isEqualTo(1);
        assertTodo(caseResult.get(0), upper, "ABC title");

        JsonNode percentResult = search(token, "%");
        assertThat(percentResult.size()).isEqualTo(1);
        assertTodo(percentResult.get(0), percent, "50% complete");

        JsonNode underscoreResult = search(token, "_");
        assertThat(underscoreResult.size()).isEqualTo(1);
        assertTodo(underscoreResult.get(0), underscore, "one_two");
    }

    // 일치하는 본인 TODO가 없으면 다른 사용자에게 일치 항목이 있어도 빈 배열을 반환한다.
    @Test
    void returnsEmptyArrayWhenOwnerHasNoMatchingTodo() throws Exception {
        String aliceToken = signupAndLogin("alice");
        String bobToken = signupAndLogin("bob");
        createTodo(bobToken, "한글 검색");

        JsonNode result = search(aliceToken, "검색");

        assertThat(result.isArray()).isTrue();
        assertThat(result.size()).isZero();
    }

    // 검색어 누락·빈 값·공백만 있는 값은 400, 토큰 없는 요청은 401과 message JSON을 반환한다.
    @Test
    void rejectsInvalidKeywordAndMissingToken() throws Exception {
        String token = signupAndLogin("alice");

        mvc.perform(get("/todos/search").header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isString());
        for (String keyword : new String[] {"", "   "}) {
            mvc.perform(get("/todos/search")
                            .header("Authorization", "Bearer " + token)
                            .param("keyword", keyword))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isString());
        }
        mvc.perform(get("/todos/search").param("keyword", "검색"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());
    }

    private String signupAndLogin(String username) throws Exception {
        mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Credentials(username, "secret-password"))))
                .andExpect(status().isCreated());

        String response = mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Credentials(username, "secret-password"))))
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

    private JsonNode search(String token, String keyword) throws Exception {
        String response = mvc.perform(get("/todos/search")
                        .header("Authorization", "Bearer " + token)
                        .param("keyword", keyword))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response);
    }

    private void assertTodo(JsonNode todo, long id, String title) {
        assertThat(todo.size()).isEqualTo(2);
        assertThat(todo.get("id").asLong()).isEqualTo(id);
        assertThat(todo.get("title").asText()).isEqualTo(title);
    }

    private static Path createTestDatabasePath() {
        try {
            return Files.createTempFile("todo-search-test-", ".db");
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 파일을 만들 수 없습니다.", exception);
        }
    }

    private record Credentials(String username, String password) {
    }

    private record TodoTitle(String title) {
    }
}
