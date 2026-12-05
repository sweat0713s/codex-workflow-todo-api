package com.example.todo.user;

import com.example.todo.auth.JwtTokenIssuer;
import com.example.todo.common.exception.DuplicateUsernameException;
import com.example.todo.common.exception.InvalidCredentialsException;
import com.example.todo.todo.TodoRepository;
import com.example.todo.user.dto.LoginRequest;
import com.example.todo.user.dto.ChangePasswordRequest;
import com.example.todo.user.dto.LoginResponse;
import com.example.todo.user.dto.SignupRequest;
import com.example.todo.user.dto.UserResponse;
import com.example.todo.user.dto.UpdateProfileRequest;
import com.example.todo.user.dto.VerifyPasswordRequest;
import java.sql.SQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;
    private final TodoRepository todos;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenIssuer tokenIssuer;

    public UserService(UserRepository users, TodoRepository todos, PasswordEncoder passwordEncoder,
            JwtTokenIssuer tokenIssuer) {
        this.users = users;
        this.todos = todos;
        this.passwordEncoder = passwordEncoder;
        this.tokenIssuer = tokenIssuer;
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long authenticatedUserId) {
        User user = users.findById(authenticatedUserId).orElseThrow(InvalidCredentialsException::new);
        return new UserResponse(user.getId(), user.getUsername());
    }

    @Transactional(readOnly = true)
    public void verifyPassword(Long authenticatedUserId, VerifyPasswordRequest request) {
        User user = users.findById(authenticatedUserId).orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }
    }

    @Transactional
    public UserResponse updateProfile(Long authenticatedUserId, UpdateProfileRequest request) {
        User user = users.findById(authenticatedUserId).orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }
        if (user.getUsername().equals(request.username())) {
            return new UserResponse(user.getId(), user.getUsername());
        }
        if (users.existsByUsername(request.username())) {
            throw new DuplicateUsernameException();
        }

        user.changeUsername(request.username());
        try {
            User saved = users.saveAndFlush(user);
            return new UserResponse(saved.getId(), saved.getUsername());
        } catch (DataIntegrityViolationException exception) {
            if (isUsernameUniqueViolation(exception)) {
                throw new DuplicateUsernameException();
            }
            throw exception;
        }
    }

    @Transactional
    public void changePassword(Long authenticatedUserId, ChangePasswordRequest request) {
        User user = users.findById(authenticatedUserId).orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }
        if (!request.newPassword().equals(request.confirmNewPassword())) {
            throw new IllegalArgumentException("새 비밀번호 확인값이 일치하지 않습니다.");
        }
        user.changePasswordHash(passwordEncoder.encode(request.newPassword()));
    }

    @Transactional
    public void deleteMe(Long authenticatedUserId) {
        User user = users.findById(authenticatedUserId).orElseThrow(InvalidCredentialsException::new);
        todos.deleteByOwner(user.getId());
        users.delete(user);
        users.flush();
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String username = request.username().trim();
        if (username.isEmpty()) {
            throw new IllegalArgumentException("사용자명을 입력해 주세요.");
        }
        User user = users.findByUsername(username).orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return new LoginResponse(tokenIssuer.issue(user.getId()));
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
