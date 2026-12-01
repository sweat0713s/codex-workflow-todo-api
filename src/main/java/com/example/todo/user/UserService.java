package com.example.todo.user;

import com.example.todo.common.exception.DuplicateUsernameException;
import com.example.todo.user.dto.SignupRequest;
import com.example.todo.user.dto.UserResponse;
import java.sql.SQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse signup(SignupRequest request) {
        String username = request.username().trim();
        if (username.isEmpty()) {
            throw new IllegalArgumentException("사용자명을 입력해 주세요.");
        }
        if (users.existsByUsername(username)) {
            throw new DuplicateUsernameException();
        }

        try {
            User saved = users.saveAndFlush(new User(username, passwordEncoder.encode(request.password())));
            return new UserResponse(saved.getId(), saved.getUsername());
        } catch (DataIntegrityViolationException exception) {
            if (isUsernameUniqueViolation(exception)) {
                throw new DuplicateUsernameException();
            }
            throw exception;
        }
    }

    private boolean isUsernameUniqueViolation(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException
                    && sqlException.getMessage() != null
                    && sqlException.getMessage().contains("UNIQUE constraint failed: users.username")) {
                return true;
            }
        }
        return false;
    }
}
