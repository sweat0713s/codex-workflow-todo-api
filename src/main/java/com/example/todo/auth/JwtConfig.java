package com.example.todo.auth;

import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {

    @Bean
    SecretKey jwtSigningKey(@Value("${JWT_SECRET:}") String encodedSecret) {
        byte[] secret;
        try {
            secret = Base64.getDecoder().decode(encodedSecret);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("JWT_SECRET는 Base64로 인코딩한 32바이트 이상의 키여야 합니다.", exception);
        }
        if (secret.length < 32) {
            throw new IllegalStateException("JWT_SECRET는 Base64로 인코딩한 32바이트 이상의 키여야 합니다.");
        }
        return new SecretKeySpec(secret, "HmacSHA256");
    }
}
