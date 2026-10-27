
package com.nearus.nearus_api.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private SecretKey signingKey;

    @BeforeEach
    void setUp() {
        signingKey = Keys.hmacShaKeyFor(
            new byte[32]
        );

        String secret = Encoders.BASE64.encode(
            signingKey.getEncoded()
        );

        jwtService = new JwtService(secret);
    }

    @Test
    void shouldValidateGeneratedToken() {
        String token = jwtService.generateToken(1L);

        assertTrue(jwtService.isValid(token));
        assertEquals("1", jwtService.extractUserId(token));
    }

    @Test
    void shouldRejectExpiredToken() {
        Instant now = Instant.now();

        String expiredToken = Jwts.builder()
            .subject("1")
            .issuedAt(Date.from(now.minusSeconds(120)))
            .expiration(Date.from(now.minusSeconds(60)))
            .signWith(signingKey)
            .compact();

        assertFalse(jwtService.isValid(expiredToken));
    }


@Test
void shouldRejectTokenSignedWithDifferentKey() {
    SecretKey anotherKey = Keys.hmacShaKeyFor(
        new byte[] {
            1, 2, 3, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 13, 14, 15, 16,
            17, 18, 19, 20, 21, 22, 23, 24,
            25, 26, 27, 28, 29, 30, 31, 32
        }
    );

    String token = Jwts.builder()
        .subject("1")
        .issuedAt(new Date())
        .expiration(Date.from(Instant.now().plusSeconds(300)))
        .signWith(anotherKey)
        .compact();

    assertFalse(jwtService.isValid(token));
}

@Test
void shouldRejectTokenWithNonNumericUserId() {
    String token = Jwts.builder()
        .subject("abc")
        .issuedAt(new Date())
        .expiration(Date.from(Instant.now().plusSeconds(300)))
        .signWith(signingKey)
        .compact();

    assertFalse(jwtService.isValid(token));
}

}
