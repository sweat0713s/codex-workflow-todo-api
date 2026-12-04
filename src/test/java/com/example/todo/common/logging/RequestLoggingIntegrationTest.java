package com.example.todo.common.logging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
import com.example.todo.auth.JwtTokenIssuer;
import com.example.todo.user.User;
import com.example.todo.user.UserRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
@Import(RequestLoggingIntegrationTest.TestEndpointConfiguration.class)
class RequestLoggingIntegrationTest {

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
    private JwtTokenIssuer tokenIssuer;

    @AfterEach
    void clearUsers() {
        users.deleteAll();
    }

    // 정상 요청의 요약이 한 번 기록되고 요청 내용과 쿼리 문자열은 제외되는지 확인한다.
    @Test
    void logsSuccessfulRequestWithoutSensitiveData(CapturedOutput output) throws Exception {
        mvc.perform(post("/users/signup")
                        .queryParam("search", "hidden-query-value")
                        .contentType("application/json")
                        .content("{\"username\":\"logging-user\",\"password\":\"hidden-password-value\"}"))
                .andExpect(status().isCreated());

        List<String> summaries = summaries(output);
        assertThat(summaries).hasSize(1);
        assertThat(summaries.get(0))
                .contains("method=POST path=/users/signup status=201 durationMs=")
                .containsPattern("at=\\d{4}-\\d{2}-\\d{2}T[^ ]+")
                .doesNotContain("hidden-query-value", "hidden-password-value", "logging-user");
    }

    // Spring Security에서 거부한 요청도 동일하게 한 번 기록되는지 확인한다.
    @Test
    void logsUnauthorizedRequestWithoutAuthorizationHeader(CapturedOutput output) throws Exception {
        mvc.perform(get("/users/me")
                        .queryParam("secret", "hidden-query-value")
                        .header("Authorization", "Bearer hidden-invalid-token"))
                .andExpect(status().isUnauthorized());

        List<String> summaries = summaries(output);
        assertThat(summaries).hasSize(1);
        assertThat(summaries.get(0))
                .contains("method=GET path=/users/me status=401 durationMs=")
                .doesNotContain("hidden-query-value", "hidden-invalid-token");
    }

    // 입력 오류는 안전한 분류와 상태만 기록하고 기존 JSON 응답을 유지한다.
    @Test
    void logsBadRequestWithoutRequestBody(CapturedOutput output) throws Exception {
        mvc.perform(post("/users/signup")
                        .contentType("application/json")
                        .content("{\"username\":\"\",\"password\":\"hidden-password-value\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isString());

        assertThat(errorEvents(output)).singleElement()
                .asString().contains("status=400 code=INVALID_REQUEST")
                .doesNotContain("hidden-password-value");
        assertThat(summaries(output)).singleElement().asString().contains("status=400");
    }

    // 중복 사용자명 오류는 실제 사용자명 없이 상태와 분류만 기록한다.
    @Test
    void logsConflictWithoutUsername(CapturedOutput output) throws Exception {
        users.save(new User("duplicate-user", "test-hash"));

        mvc.perform(post("/users/signup")
                        .contentType("application/json")
                        .content("{\"username\":\"duplicate-user\",\"password\":\"hidden-password-value\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isString());

        assertThat(errorEvents(output)).singleElement()
                .asString().contains("status=409 code=DUPLICATE_USERNAME")
                .doesNotContain("duplicate-user", "hidden-password-value");
    }

    // 로그인 자격 증명 오류도 기존 401 응답과 안전한 분류를 유지한다.
    @Test
    void logsInvalidCredentialsWithoutPassword(CapturedOutput output) throws Exception {
        mvc.perform(post("/users/login")
                        .contentType("application/json")
                        .content("{\"username\":\"unknown-user\",\"password\":\"hidden-password-value\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());

        assertThat(errorEvents(output)).singleElement()
                .asString().contains("status=401 code=INVALID_CREDENTIALS")
                .doesNotContain("unknown-user", "hidden-password-value");
    }

    // 인증 단계에서 거부한 요청과 존재하지 않는 TODO도 각각 분류한다.
    @Test
    void logsAuthenticationAndNotFoundSeparately(CapturedOutput output) throws Exception {
        Long userId = users.save(new User("missing-todo-user", "test-hash")).getId();
        String token = tokenIssuer.issue(userId);

        mvc.perform(get("/todos/999999").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isString());
        mvc.perform(get("/users/me").header("Authorization", "Bearer hidden-invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString());

        assertThat(errorEvents(output)).hasSize(2)
                .anySatisfy(line -> assertThat(line).contains("status=404 code=TODO_NOT_FOUND"))
                .anySatisfy(line -> assertThat(line).contains("status=401 code=AUTHENTICATION_REQUIRED"));
        assertThat(errorEvents(output)).allSatisfy(line ->
                assertThat(line).doesNotContain(token, "hidden-invalid-token", "missing-todo-user"));
    }

    // 처리되지 않은 예외는 메시지 없이 예외 종류와 발생 위치만 기록한 뒤 그대로 전파한다.
    @Test
    void logsUnexpectedErrorWithoutChangingException(CapturedOutput output) {
        Long userId = users.save(new User("unexpected-user", "test-hash")).getId();
        String token = tokenIssuer.issue(userId);

        assertThatThrownBy(() -> mvc.perform(get("/test/logging/unexpected")
                        .header("Authorization", "Bearer " + token)))
                .hasCauseInstanceOf(IllegalStateException.class);

        assertThat(errorEvents(output)).singleElement()
                .asString().contains("unhandled request error type=java.lang.IllegalStateException origin=")
                .doesNotContain(token, "hidden-exception-secret", "unexpected-user");
        assertThat(summaries(output)).singleElement().asString().contains("status=500");
    }

    private static List<String> errorEvents(CapturedOutput output) {
        return output.getAll().lines().filter(line -> line.contains("handled request error")
                || line.contains("unhandled request error")).toList();
    }

    private static List<String> summaries(CapturedOutput output) {
        return output.getAll().lines().filter(line -> line.contains("RequestLoggingFilter")
                && line.contains("request at=")).toList();
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-request-logging-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }

    @TestConfiguration
    static class TestEndpointConfiguration {

        @Bean
        UnexpectedEndpoint unexpectedEndpoint() {
            return new UnexpectedEndpoint();
        }
    }

    @RestController
    static class UnexpectedEndpoint {

        @GetMapping("/test/logging/unexpected")
        void fail() {
            throw new IllegalStateException("hidden-exception-secret");
        }
    }
}
