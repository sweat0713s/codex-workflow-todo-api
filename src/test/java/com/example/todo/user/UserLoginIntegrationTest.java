package com.example.todo.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
import com.example.todo.user.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.spec.SecretKeySpec;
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
class UserLoginIntegrationTest {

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
    private ObjectMapper objectMapper;

    @AfterEach
    void clearUsers() {
        users.deleteAll();
    }

    // 가입 후 로그인으로 발급한 JWT의 서명 방식, 사용자 ID, 1시간 만료를 확인한다.
    @Test
    void signsUpThenLogsInWithTrimmedUsernameAndIssuesOneHourJwt() throws Exception {
        String signupResponse = mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"  Alice  \",\"password\":\" pass word \"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long userId = objectMapper.readTree(signupResponse).get("id").asLong();

        String loginResponse = mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\" Alice \",\"password\":\" pass word \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isString())
                .andReturn().getResponse().getContentAsString();
        String token = objectMapper.readTree(loginResponse).get("access_token").asText();

        var jwt = Jwts.parser()
                .verifyWith(new SecretKeySpec(Base64.getDecoder().decode(TestJwtSecret.BASE64), "HmacSHA256"))
                .build()
                .parseSignedClaims(token);
        assertThat(jwt.getHeader().getAlgorithm()).isEqualTo("HS256");
        assertThat(jwt.getPayload().getSubject()).isEqualTo(Long.toString(userId));
        Instant issuedAt = jwt.getPayload().getIssuedAt().toInstant();
        assertThat(issuedAt).isBetween(Instant.now().minusSeconds(30), Instant.now());
        assertThat(Duration.between(issuedAt, jwt.getPayload().getExpiration().toInstant()))
                .isEqualTo(Duration.ofHours(1));
    }

    // 존재하지 않는 사용자와 틀린 비밀번호를 같은 401 응답으로 처리하는지 확인한다.
    @Test
    void rejectsUnknownUsernameAndWrongPasswordWithoutRevealingWhichFailed() throws Exception {
        mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret\"}"))
                .andExpect(status().isCreated());

        String wrongPassword = mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.access_token").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        String unknownUsername = mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"missing\",\"password\":\"secret\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isString())
                .andReturn().getResponse().getContentAsString();
        assertThat(objectMapper.readTree(wrongPassword).get("message"))
                .isEqualTo(objectMapper.readTree(unknownUsername).get("message"));
    }

    // 누락·공백·잘못된 타입 또는 JSON 형식의 로그인 요청을 400으로 거부하는지 확인한다.
    @Test
    void rejectsInvalidLoginInput() throws Exception {
        String[] invalidBodies = {
                "{}",
                "{\"username\":\"   \",\"password\":\"secret\"}",
                "{\"username\":\"alice\",\"password\":\"   \"}",
                "{\"username\":123,\"password\":\"secret\"}",
                "{broken-json"
        };
        for (String body : invalidBodies) {
            mvc.perform(post("/users/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isString());
        }
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-login-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException exception) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", exception);
        }
    }
}
