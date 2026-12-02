package com.example.todo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.auth.JwtTokenIssuer;
import com.example.todo.user.User;
import com.example.todo.user.UserRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest
@AutoConfigureMockMvc
@Import(BearerAuthenticationIntegrationTest.TestEndpointConfiguration.class)
class BearerAuthenticationIntegrationTest {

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

    // 테스트에서만 등록한 보호 경로가 JWT의 사용자 ID를 인증 정보로 받는지 확인한다.
    @Test
    void passesVerifiedUserIdToProtectedEndpoint() throws Exception {
        Long userId = users.save(new User("bearer-user", "test-hash")).getId();
        String token = tokenIssuer.issue(userId);

        mvc.perform(get("/test/authenticated-user")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(userId.toString()));
    }

    @TestConfiguration
    static class TestEndpointConfiguration {

        @Bean
        TestEndpoint testEndpoint() {
            return new TestEndpoint();
        }
    }

    @RestController
    static class TestEndpoint {

        @GetMapping("/test/authenticated-user")
        Long authenticatedUser(Authentication authentication) {
            return (Long) authentication.getPrincipal();
        }
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-bearer-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
