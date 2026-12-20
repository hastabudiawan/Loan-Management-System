package com.lms.identity.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CurrentUserTest {

    private static CurrentUser user(boolean allBranches, Set<String> branches, Set<LmsRole> roles) {
        return new CurrentUser(UUID.randomUUID(), "sub-1", "budi", "Budi", roles, allBranches, branches);
    }

    @Test
    void penggunaSemuaCabangBolehMengaksesCabangMana_pun() {
        CurrentUser pusat = user(true, Set.of(), Set.of(LmsRole.ADMIN));

        assertThat(pusat.canAccessBranch("JKT01")).isTrue();
        assertThat(pusat.canAccessBranch("BDG01")).isTrue();
    }

    @Test
    void penggunaTerbatasHanyaMengaksesCabangYangDitugaskan() {
        CurrentUser cabang = user(false, Set.of("JKT01"), Set.of(LmsRole.ANALYST));

        assertThat(cabang.canAccessBranch("JKT01")).isTrue();
        assertThat(cabang.canAccessBranch("BDG01")).isFalse();
    }

    @Test
    void penggunaTanpaPenugasanTidakMengaksesCabangApaPun() {
        CurrentUser kosong = user(false, Set.of(), Set.of(LmsRole.ANALYST));

        assertThat(kosong.canAccessBranch("JKT01")).isFalse();
    }

    @Test
    void memeriksaPeran() {
        CurrentUser analis = user(false, Set.of(), Set.of(LmsRole.ANALYST));

        assertThat(analis.hasRole(LmsRole.ANALYST)).isTrue();
        assertThat(analis.hasRole(LmsRole.ADMIN)).isFalse();
    }

    @Test
    void koleksiTidakDapatDiubahDariLuar() {
        CurrentUser analis = user(false, Set.of("JKT01"), Set.of(LmsRole.ANALYST));

        assertThatThrownBy(() -> analis.branchCodes().add("BDG01")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> analis.roles().add(LmsRole.ADMIN)).isInstanceOf(UnsupportedOperationException.class);
    }
}