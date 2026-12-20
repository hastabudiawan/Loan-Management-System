package com.lms.identity.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class SecurityAuditorAwareTest {

    private final SecurityAuditorAware auditorAware = new SecurityAuditorAware();

    @AfterEach
    void bersihkanKonteks() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void tanpaAutentikasiDicatatSebagaiSystem() {
        assertThat(auditorAware.getCurrentAuditor()).contains("system");
    }

    @Test
    void penggunaAnonimDicatatSebagaiSystem() {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "key", "anonymous", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));

        assertThat(auditorAware.getCurrentAuditor()).contains("system");
    }

    @Test
    void penggunaTerautentikasiDicatatDenganNamanya() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("budi", "n/a", List.of()));

        assertThat(auditorAware.getCurrentAuditor()).contains("budi");
    }

    @Test
    void namaTerlaluPanjangDipotongSeratusKarakter() {
        String panjang = "a".repeat(150);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(panjang, "n/a", List.of()));

        assertThat(auditorAware.getCurrentAuditor()).hasValueSatisfying(
                nama -> assertThat(nama).hasSize(100));
    }
}