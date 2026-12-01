package com.example.todo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TodoApplication {

    public static void main(String[] args) {
        createDataDirectory(Path.of("data"));
        SpringApplication.run(TodoApplication.class, args);
    }

    static void createDataDirectory(Path directory) {
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new IllegalStateException("SQLite 데이터 디렉터리를 생성할 수 없습니다.", e);
        }
    }
}
