package com.example.community_api.global.security;

import com.example.community_api.global.config.JwtProperties;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class JwtProviderTest {

    private static final String TEST_SECRET =
            Base64.getEncoder().encodeToString(
                    "0123456789abcdef0123456789abcdef"
                            .getBytes(StandardCharsets.UTF_8)
            );

    private JwtProvider jwtProvider;

    private SecretKey secretKey;

    @BeforeEach
    void setUp() {
        JwtProperties jwtProperties = new JwtProperties();

        jwtProperties.setSecret(TEST_SECRET);
        jwtProperties.setAccessTokenExpiration(60000);

        jwtProvider = new JwtProvider(jwtProperties);
        jwtProvider.init();

        secretKey = Keys.hmacShaKeyFor(
                Base64.getDecoder().decode(TEST_SECRET)
        );
    }

    @Test
    void AccessToken_생성_성공() {
        Long userId = 1L;

        String token = jwtProvider.createAccessToken(userId);

        assertThat(token).isNotBlank();
    }

    @Test
    void 유효한_JWT_검증_성공() {
        String token = jwtProvider.createAccessToken(1L);

        boolean result = jwtProvider.validateToken(token);

        assertThat(result).isTrue();
    }

    @Test
    void 잘못된_JWT_검증_실패() {
        String token = "invalid.jwt.token";

        boolean result = jwtProvider.validateToken(token);

        assertThat(result).isFalse();
    }

    @Test
    void 만료된_JWT_검증_실패() {
        Instant now = Instant.now();

        String expiredToken = Jwts.builder()
                .subject("1")
                .issuedAt(Date.from(now.minusSeconds(120)))
                .expiration(Date.from(now.minusSeconds(60)))
                .signWith(secretKey)
                .compact();

        boolean result = jwtProvider.validateToken(expiredToken);

        assertThat(result).isFalse();
    }

    @Test
    void JWT에서_사용자_ID_추출_성공() {
        Long expectedUserId = 10L;

        String token = jwtProvider.createAccessToken(expectedUserId);

        Long actualUserId = jwtProvider.getUserId(token);

        assertThat(actualUserId).isEqualTo(expectedUserId);
    }

    @Test
    void null_JWT_검증_실패() {

        boolean result = jwtProvider.validateToken(null);

        assertThat(result).isFalse();
    }

    @Test
    void 빈_문자열_JWT_검증_실패() {

        boolean result = jwtProvider.validateToken("");

        assertThat(result).isFalse();
    }

    @Test
    void 잘못된_서명의_JWT_검증_실패() {

        SecretKey anotherSecretKey = Keys.hmacShaKeyFor(
                "abcdef0123456789abcdef0123456789"
                        .getBytes(StandardCharsets.UTF_8)
        );

        String token = Jwts.builder()
                .subject("1")
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(60)))
                .signWith(anotherSecretKey)
                .compact();

        boolean result = jwtProvider.validateToken(token);

        assertThat(result).isFalse();
    }
}
