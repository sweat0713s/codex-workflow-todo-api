package com.example.todo.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
import com.example.todo.auth.JwtTokenIssuer;
import com.example.todo.user.User;
import com.example.todo.user.UserRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import javax.crypto.spec.SecretKeySpec;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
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

    // 토큰이 없으면 보호 경로에서 JSON 401을 반환한다.
    @Test
    void rejectsMissingToken() throws Exception {
        expectUnauthorized(null);
    }

    // Bearer 형식이 아니거나 값이 비어 있으면 보호 경로에서 JSON 401을 반환한다.
    @Test
    void rejectsMalformedBearerHeaders() throws Exception {
        expectUnauthorized("Basic abc");
        expectUnauthorized("Bearer ");
    }

    // 서명 검증이 불가능한 토큰은 JSON 401을 반환한다.
    @Test
    void rejectsInvalidToken() throws Exception {
        expectUnauthorized("Bearer invalid.token.value");
    }

    // 서명은 유효하지만 만료된 토큰도 JSON 401을 반환한다.
    @Test
    void rejectsExpiredToken() throws Exception {
        Long userId = users.save(new User("expired-user", "test-hash")).getId();
        var key = new SecretKeySpec(Base64.getDecoder().decode(TestJwtSecret.BASE64), "HmacSHA256");
        String token = Jwts.builder().subject(userId.toString())
                .issuedAt(Date.from(Instant.now().minusSeconds(120)))
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(key, Jwts.SIG.HS256).compact();

        expectUnauthorized("Bearer " + token);
    }

    // 토큰이 없어도 회원가입과 로그인은 공개 경로로 호출할 수 있다.
    @Test
    void permitsSignupAndLoginWithoutToken() throws Exception {
        mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"public-user\",\"password\":\"secret\"}"))
                .andExpect(status().isCreated());

        mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"public-user\",\"password\":\"secret\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isString());
    }

    private void expectUnauthorized(String authorization) throws Exception {
        var request = get("/test/authenticated-user");
        if (authorization != null) {
            request.header("Authorization", authorization);
        }
        mvc.perform(request)
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").isString());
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
