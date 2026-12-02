package com.example.todo.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.todo.user.UserRepository;
import io.jsonwebtoken.Jwts;
import java.time.Instant;
import java.util.Arrays;
import java.util.Date;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;

class JwtTokenVerifierTest {

    private static final long USER_ID = 42L;
    private static final byte[] KEY_BYTES = new byte[64];

    static {
        Arrays.fill(KEY_BYTES, (byte) 7);
    }

    private final SecretKey signingKey = new SecretKeySpec(KEY_BYTES, "HmacSHA256");
    private final UserRepository users = mock(UserRepository.class);
    private final JwtTokenVerifier verifier = new JwtTokenVerifier(signingKey, users);

    // 유효한 토큰의 사용자 ID를 반환하고 실제 사용자 존재 여부를 확인한다.
    @Test
    void returnsExistingUserIdForValidToken() {
        when(users.existsById(USER_ID)).thenReturn(true);

        assertThat(verifier.verify(token("42", past(), future(), signingKey))).isEqualTo(USER_ID);
        verify(users).existsById(USER_ID);
    }

    // 같은 알고리즘이더라도 다른 키로 서명된 토큰은 거부한다.
    @Test
    void rejectsWrongSignature() {
        byte[] otherBytes = new byte[64];
        Arrays.fill(otherBytes, (byte) 8);
        SecretKey otherKey = new SecretKeySpec(otherBytes, "HmacSHA256");

        assertThatThrownBy(() -> verifier.verify(token("42", past(), future(), otherKey)))
                .isInstanceOf(InvalidTokenException.class);
    }

    // 검증 키와 동일한 바이트를 사용해도 HS256 이외의 알고리즘은 거부한다.
    @Test
    void rejectsWrongAlgorithm() {
        SecretKey hs384Key = new SecretKeySpec(KEY_BYTES, "HmacSHA384");
        String jwt = Jwts.builder().subject("42").issuedAt(past()).expiration(future())
                .signWith(hs384Key, Jwts.SIG.HS384).compact();

        assertThatThrownBy(() -> verifier.verify(jwt)).isInstanceOf(InvalidTokenException.class);
    }

    // 만료 시각이 지난 토큰은 거부한다.
    @Test
    void rejectsExpiredToken() {
        assertThatThrownBy(() -> verifier.verify(token("42", Date.from(Instant.now().minusSeconds(120)),
                Date.from(Instant.now().minusSeconds(60)), signingKey)))
                .isInstanceOf(InvalidTokenException.class);
    }

    // 필수 sub 클레임이 없으면 거부한다.
    @Test
    void rejectsMissingSubject() {
        String jwt = Jwts.builder().issuedAt(past()).expiration(future())
                .signWith(signingKey, Jwts.SIG.HS256).compact();

        assertThatThrownBy(() -> verifier.verify(jwt)).isInstanceOf(InvalidTokenException.class);
    }

    // 필수 iat 클레임이 없으면 거부한다.
    @Test
    void rejectsMissingIssuedAt() {
        String jwt = Jwts.builder().subject("42").expiration(future())
                .signWith(signingKey, Jwts.SIG.HS256).compact();

        assertThatThrownBy(() -> verifier.verify(jwt)).isInstanceOf(InvalidTokenException.class);
    }

    // 필수 exp 클레임이 없으면 거부한다.
    @Test
    void rejectsMissingExpiration() {
        String jwt = Jwts.builder().subject("42").issuedAt(past())
                .signWith(signingKey, Jwts.SIG.HS256).compact();

        assertThatThrownBy(() -> verifier.verify(jwt)).isInstanceOf(InvalidTokenException.class);
    }

    // 숫자가 아닌 sub는 사용자 ID로 사용할 수 없어 거부한다.
    @Test
    void rejectsMalformedUserId() {
        assertThatThrownBy(() -> verifier.verify(token("not-a-number", past(), future(), signingKey)))
                .isInstanceOf(InvalidTokenException.class);
    }

    // 올바르게 서명됐더라도 해당 사용자가 없으면 거부한다.
    @Test
    void rejectsNonexistentUser() {
        when(users.existsById(USER_ID)).thenReturn(false);

        assertThatThrownBy(() -> verifier.verify(token("42", past(), future(), signingKey)))
                .isInstanceOf(InvalidTokenException.class);
        verify(users).existsById(USER_ID);
    }

    private String token(String subject, Date issuedAt, Date expiration, SecretKey key) {
        return Jwts.builder().subject(subject).issuedAt(issuedAt).expiration(expiration)
                .signWith(key, Jwts.SIG.HS256).compact();
    }

    private Date past() {
        return Date.from(Instant.now().minusSeconds(60));
    }

    private Date future() {
        return Date.from(Instant.now().plusSeconds(3600));
    }
}
