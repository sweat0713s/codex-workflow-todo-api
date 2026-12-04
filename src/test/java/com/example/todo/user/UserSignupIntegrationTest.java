package com.example.todo.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.TestJwtSecret;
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
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class UserSignupIntegrationTest {

    private static final Path TEST_DATABASE = createTestDatabasePath();

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + TEST_DATABASE);
        registry.add("JWT_SECRET", () -> TestJwtSecret.BASE64);
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @AfterEach
    void clearUsers() {
        users.deleteAll();
    }

    // 가입 시 사용자명 공백을 제거하고 원래 비밀번호를 검증할 수 있는 해시로 저장하는지 확인한다.
    @Test
    void signsUpWithTrimmedUsernameAndHashedOriginalPassword() throws Exception {
        mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"  Alice  \",\"password\":\" pass word \"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").value("Alice"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        User saved = users.findAll().get(0);
        assertThat(saved.getUsername()).isEqualTo("Alice");
        assertThat(saved.getPasswordHash()).isNotEqualTo(" pass word ");
        assertThat(passwordEncoder.matches(" pass word ", saved.getPasswordHash())).isTrue();
        assertThat(passwordEncoder.matches("pass word", saved.getPasswordHash())).isFalse();
    }

    // 공백 제거 후 같은 사용자명으로 다시 가입하면 409를 반환하는지 확인한다.
    @Test
    void rejectsDuplicateUsernameAfterTrimming() throws Exception {
        users.saveAndFlush(new User("alice", "stored-hash"));

        mvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\" alice \",\"password\":\"secret\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isString());

        assertThat(users.count()).isEqualTo(1);
    }

    // 누락·공백·잘못된 타입 또는 JSON 형식의 가입 요청을 400으로 거부하는지 확인한다.
    @Test
    void rejectsMissingBlankAndMalformedInput() throws Exception {
        String[] invalidBodies = {
                "{}",
                "{\"username\":\"   \",\"password\":\"secret\"}",
                "{\"username\":\"alice\",\"password\":\"   \"}",
                "{\"username\":null,\"password\":\"secret\"}",
                "{\"username\":123,\"password\":\"secret\"}",
                "{broken-json"
        };

        for (String body : invalidBodies) {
            mvc.perform(post("/users/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isString());
        }

        assertThat(users.count()).isZero();
    }

    private static Path createTestDatabasePath() {
        try {
            Path directory = Files.createTempDirectory("todo-signup-test-");
            Path database = directory.resolve("todo.db");
            directory.toFile().deleteOnExit();
            database.toFile().deleteOnExit();
            return database;
        } catch (IOException e) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", e);
        }
    }
}
