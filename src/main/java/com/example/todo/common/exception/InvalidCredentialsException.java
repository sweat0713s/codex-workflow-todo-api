package com.example.todo.common.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("사용자명 또는 비밀번호가 올바르지 않습니다.");
    }
}
