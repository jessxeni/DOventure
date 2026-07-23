package com.example.app.security;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil jwtUtil(long expirationMs) {
        JwtUtil util = new JwtUtil();
        ReflectionTestUtils.setField(util, "jwtSecret", "MyVerySecureSecretKeyForJWTTokenGenerationAndValidation12345");
        ReflectionTestUtils.setField(util, "jwtExpirationMs", expirationMs);
        return util;
    }

    @Test
    void generatedTokenIsValidAndContainsExpectedIdentity() {
        JwtUtil jwtUtil = jwtUtil(3_600_000L);
        String token = jwtUtil.generateToken("alice", 42L);

        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("alice");
        assertThat(jwtUtil.extractUserId(token)).isEqualTo(42L);
    }

    @Test
    void tamperedAndMalformedTokensAreRejected() {
        JwtUtil jwtUtil = jwtUtil(3_600_000L);
        String token = jwtUtil.generateToken("alice", 42L);
        String[] parts = token.split("\\.");
        String tampered = parts[0] + "." + parts[1] + "." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString("bad-signature".getBytes(StandardCharsets.UTF_8));

        assertThat(jwtUtil.validateToken("not-a-jwt")).isFalse();
        assertThat(jwtUtil.validateToken("")).isFalse();
        assertThat(jwtUtil.validateToken(null)).isFalse();
        assertThat(jwtUtil.validateToken(tampered)).isFalse();
        assertThat(jwtUtil.extractUsername("not-a-jwt")).isNull();
        assertThat(jwtUtil.extractUsername(null)).isNull();
        assertThat(jwtUtil.extractUserId("")).isNull();
        assertThat(jwtUtil.extractUserId(null)).isNull();
    }

    @Test
    void expiredTokenIsRejected() {
        JwtUtil jwtUtil = jwtUtil(-1_000L);
        String token = jwtUtil.generateToken("alice", 42L);


        assertThat(jwtUtil.validateToken(token)).isFalse();
        assertThat(jwtUtil.extractUsername(token)).isNull();
        assertThat(jwtUtil.extractUserId(token)).isNull();
    }
}
