package com.example.todo.auth;

import com.example.todo.user.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JwtTokenVerifier {

    private final SecretKey signingKey;
    private final UserRepository users;

    public JwtTokenVerifier(SecretKey signingKey, UserRepository users) {
        this.signingKey = signingKey;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public Long verify(String token) {
        try {
            var jwt = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token);
            if (!"HS256".equals(jwt.getHeader().getAlgorithm())) {
                throw new InvalidTokenException();
            }

            Claims claims = jwt.getPayload();
            Date issuedAt = claims.getIssuedAt();
            Date expiresAt = claims.getExpiration();
            String subject = claims.getSubject();
            if (subject == null || subject.isBlank() || issuedAt == null || expiresAt == null
                    || !issuedAt.before(expiresAt) || issuedAt.after(new Date())) {
                throw new InvalidTokenException();
            }

            long userId = Long.parseLong(subject);
            if (!users.existsById(userId)) {
                throw new InvalidTokenException();
            }
            return userId;
        } catch (JwtException | IllegalArgumentException exception) {
            throw new InvalidTokenException(exception);
        }
    }
}
