package com.example.todo.common.logging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class RequestLoggingIntegrationTest {

    private static final Path TEST_DATABASE = createTestDatabasePath();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + TEST_DATABASE);
        registry.add("JWT_SECRET", () -> TestJwtSecret.BASE64);
    }

    @Autowired
    private MockMvc mvc;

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
}
