package com.example.todo.user;

import com.example.todo.user.dto.SignupRequest;
import com.example.todo.user.dto.ChangePasswordRequest;
import com.example.todo.user.dto.LoginRequest;
import com.example.todo.user.dto.LoginResponse;
import com.example.todo.user.dto.UserResponse;
import com.example.todo.user.dto.UpdateProfileRequest;
import com.example.todo.user.dto.VerifyPasswordRequest;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse signup(@Valid @RequestBody SignupRequest request) {
        return users.signup(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return users.login(request);
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return users.me((Long) authentication.getPrincipal());
    }

    @PostMapping("/me/verify-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verifyPassword(Authentication authentication, @Valid @RequestBody VerifyPasswordRequest request) {
        users.verifyPassword((Long) authentication.getPrincipal(), request);
    }

    @PutMapping("/me")
    public UserResponse updateProfile(Authentication authentication, @RequestBody JsonNode request) {
        return users.updateProfile((Long) authentication.getPrincipal(), UpdateProfileRequest.from(request));
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(Authentication authentication, @Valid @RequestBody ChangePasswordRequest request) {
        users.changePassword((Long) authentication.getPrincipal(), request);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMe(Authentication authentication) {
        users.deleteMe((Long) authentication.getPrincipal());
    }
}
