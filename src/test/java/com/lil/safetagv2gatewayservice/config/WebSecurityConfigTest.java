package com.lil.safetagv2gatewayservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebSecurityConfigTest {

    @Test
    void rolesClaimProducesRolePrefixedAuthority() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .subject("user-1")
                .claim("roles", "ADMIN")
                .build();

        var authentication = new WebSecurityConfig()
                .jwtAuthenticationConverter()
                .convert(jwt)
                .block();

        assertNotNull(authentication);
        assertEquals(
                List.of("ROLE_ADMIN"),
                authentication.getAuthorities().stream()
                        .map(authority -> authority.getAuthority())
                        .toList()
        );
    }

    @Test
    void corsAllowsLocalFrontendAndPreflightRequestHeaders() {
        CorsConfigurationSource source = new WebSecurityConfig().corsConfigurationSource();
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.options("/api/v1/auth/login").build()
        );
        CorsConfiguration configuration = source.getCorsConfiguration(exchange);

        assertNotNull(configuration);
        assertEquals("http://localhost:3000", configuration.checkOrigin("http://localhost:3000"));
        assertNull(configuration.checkOrigin("https://untrusted.example"));
        assertTrue(configuration.getAllowedMethods().contains("POST"));
        assertTrue(configuration.getAllowedHeaders().contains("Content-Type"));
    }
}
