package com.enterprise.agent.admin.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("test-jwt-secret-key-at-least-256-bits-long-for-hs256!!");
        properties.setAccessTokenExpireSeconds(900);
        properties.setRefreshTokenExpireSeconds(604800);
        jwtTokenProvider = new JwtTokenProvider(properties);
    }

    @Test
    void shouldGenerateAndParseAccessToken() {
        SecurityUserDetails user = new SecurityUserDetails(
                1L, "admin", "hash", "ACTIVE", List.of("SUPER_ADMIN"), List.of("dashboard:read"));

        String token = jwtTokenProvider.generateAccessToken(user);
        var claims = jwtTokenProvider.parseToken(token);

        assertTrue(jwtTokenProvider.isAccessToken(claims));
        assertFalse(jwtTokenProvider.isRefreshToken(claims));
        assertEquals(1L, jwtTokenProvider.getUserId(claims));
        assertEquals("admin", claims.getSubject());
    }

    @Test
    void shouldGenerateAndParseRefreshToken() {
        SecurityUserDetails user = new SecurityUserDetails(
                1L, "admin", "hash", "ACTIVE", List.of("SUPER_ADMIN"), List.of());

        String token = jwtTokenProvider.generateRefreshToken(user);
        var claims = jwtTokenProvider.parseToken(token);

        assertTrue(jwtTokenProvider.isRefreshToken(claims));
        assertFalse(jwtTokenProvider.isAccessToken(claims));
    }
}
