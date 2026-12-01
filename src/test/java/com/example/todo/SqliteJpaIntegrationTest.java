package com.example.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.todo.todo.Todo;
import com.example.todo.todo.TodoRepository;
import com.example.todo.user.User;
import com.example.todo.user.UserRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class SqliteJpaIntegrationTest {

    private static final Path TEST_DIRECTORY = createTestDirectory();
    private static final Path TEST_DATABASE = TEST_DIRECTORY.resolve("todo.db");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        assertThat(TEST_DATABASE).doesNotExist();
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + TEST_DATABASE);
        registry.add("JWT_SECRET", () -> TestJwtSecret.BASE64);
    }

    @Autowired
    private UserRepository users;

    @Autowired
    private TodoRepository todos;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clearRows() {
        todos.deleteAll();
        users.deleteAll();
    }

    @AfterEach
    void clearRowsAfterTest() {
        todos.deleteAll();
        users.deleteAll();
    }

    // DB 파일의 상위 디렉터리가 없을 때 애플리케이션이 생성하는지 확인한다.
    @Test
    void createsMissingDatabaseDirectory(@TempDir Path temporaryDirectory) {
        Path directory = temporaryDirectory.resolve("nested").resolve("data");

        TodoApplication.createDataDirectory(directory);

        assertThat(directory).isDirectory();
    }

    // 빈 SQLite DB에 테이블이 생성되고 JPA 저장·조회와 자동 ID가 동작하는지 확인한다.
    @Test
    void createsTablesAndPersistsEntitiesWithGeneratedIds() {
        assertThat(TEST_DATABASE).exists();
        assertThat(jdbc.queryForList("SELECT name FROM sqlite_master WHERE type='table'", String.class))
                .contains("users", "todos");
        assertThat(jdbc.queryForList("PRAGMA foreign_key_list(todos)"))
                .anySatisfy(key -> {
                    assertThat(key.get("table")).isEqualTo("users");
                    assertThat(key.get("from")).isEqualTo("user_id");
                    assertThat(key.get("to")).isEqualTo("id");
                });
        assertThat(jdbc.queryForList("PRAGMA table_info(users)"))
                .anySatisfy(column -> {
                    assertThat(column.get("name")).isEqualTo("id");
                    assertThat(((Number) column.get("pk")).intValue()).isEqualTo(1);
                });
        assertThat(jdbc.queryForList("PRAGMA table_info(todos)"))
                .anySatisfy(column -> {
                    assertThat(column.get("name")).isEqualTo("id");
                    assertThat(((Number) column.get("pk")).intValue()).isEqualTo(1);
                });

        User savedUser = users.saveAndFlush(new User("alice", "hash"));
        Todo savedTodo = todos.saveAndFlush(new Todo("first", savedUser));

        assertThat(savedUser.getId()).isPositive();
        assertThat(savedTodo.getId()).isPositive();
        assertThat(users.findById(savedUser.getId())).get()
                .extracting(User::getUsername).isEqualTo("alice");
        assertThat(todos.findById(savedTodo.getId())).get()
                .extracting(Todo::getTitle).isEqualTo("first");
        assertThat(jdbc.queryForObject("SELECT user_id FROM todos WHERE id = ?", Long.class, savedTodo.getId()))
                .isEqualTo(savedUser.getId());
    }

    // 사용자와 TODO 테이블의 필수값·중복·외래 키 제약이 실제 DB에서 적용되는지 확인한다.
    @Test
    void enforcesNotNullUniqueAndForeignKeyConstraints() {
        User user = users.saveAndFlush(new User("alice", "hash"));

        assertThatThrownBy(() -> jdbc.update("INSERT INTO users(username, password_hash) VALUES (?, ?)",
                "alice", "another-hash")).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO users(username, password_hash) VALUES (?, ?)",
                null, "hash")).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO users(username, password_hash) VALUES (?, ?)",
                "bob", null)).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO todos(title, user_id) VALUES (?, ?)",
                null, user.getId())).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO todos(title, user_id) VALUES (?, ?)",
                "todo", null)).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO todos(title, user_id) VALUES (?, ?)",
                "todo", user.getId() + 1000)).isInstanceOf(DataAccessException.class);
    }

    // 서로 다른 DB 연결에서도 외래 키 검사가 활성화되는지 확인한다.
    @Test
    void enablesForeignKeysOnEachConnection() throws Exception {
        try (Connection first = dataSource.getConnection(); Connection second = dataSource.getConnection()) {
            assertThat(foreignKeysEnabled(first)).isEqualTo(1);
            assertThat(foreignKeysEnabled(second)).isEqualTo(1);
        }
    }

    private static int foreignKeysEnabled(Connection connection) throws Exception {
        try (var statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA foreign_keys")) {
            result.next();
            return result.getInt(1);
        }
    }

    private static Path createTestDirectory() {
        try {
            Path directory = Files.createTempDirectory("todo-sqlite-test-");
            directory.toFile().deleteOnExit();
            directory.resolve("todo.db").toFile().deleteOnExit();
            return directory;
        } catch (IOException e) {
            throw new IllegalStateException("테스트 DB 디렉터리를 생성할 수 없습니다.", e);
        }
    }
}
