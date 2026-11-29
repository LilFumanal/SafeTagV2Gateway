package com.lil.safetagv2gatewayservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
}
