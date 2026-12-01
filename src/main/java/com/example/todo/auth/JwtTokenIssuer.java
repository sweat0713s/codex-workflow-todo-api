package com.example.todo.auth;

import io.jsonwebtoken.Jwts;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenIssuer {

    private final SecretKey signingKey;

    public JwtTokenIssuer(SecretKey signingKey) {
        this.signingKey = signingKey;
    }

    public String issue(Long userId) {
        Instant issuedAt = Instant.now();
        return Jwts.builder()
                .subject(userId.toString())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(issuedAt.plus(1, ChronoUnit.HOURS)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }
}
