package com.lms.identity.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class KeycloakRealmRoleConverterTest {

    private final KeycloakRealmRoleConverter converter = new KeycloakRealmRoleConverter();

    private static Jwt jwtWith(Map<String, Object> extraClaims) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-1")
                .claims(claims -> claims.putAll(extraClaims))
                .build();
    }

    @Test
    void mengubahPeranRealmMenjadiOtoritasBerawalanRole() {
        Jwt jwt = jwtWith(Map.of("realm_access", Map.of("roles", List.of("ADMIN", "ANALYST"))));

        assertThat(converter.convert(jwt))
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_ANALYST");
    }

    @Test
    void mengabaikanPeranBawaanKeycloakDanPeranTakDikenal() {
        Jwt jwt = jwtWith(Map.of("realm_access", Map.of("roles",
                List.of("offline_access", "uma_authorization", "default-roles-lms", "SUPERUSER", "APPROVER"))));

        assertThat(converter.convert(jwt))
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_APPROVER");
    }

    @Test
    void tanpaKlaimRealmAccessTidakMenghasilkanOtoritas() {
        assertThat(converter.convert(jwtWith(Map.of()))).isEmpty();
    }

    @Test
    void bentukKlaimTakTerdugaDiabaikan() {
        Jwt jwt = jwtWith(Map.of("realm_access", Map.of("roles", "bukan-daftar")));

        assertThat(converter.convert(jwt)).isEmpty();
    }
}