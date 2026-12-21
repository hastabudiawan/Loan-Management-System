package com.lms.customer.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lms.common.error.BusinessException;
import com.lms.customer.api.KycStatus;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class CustomerTest {

    private static final Instant NOW = Instant.parse("2026-12-20T03:00:00Z");

    private static Customer.Profile profile(String fullName, String phone) {
        return new Customer.Profile(fullName, "Jakarta", LocalDate.of(1990, 5, 17), phone, null,
                "Jl. Merdeka 1", "Jakarta", null, null, null, null);
    }

    private static Customer newCustomer(String createdBy) {
        Customer customer = Customer.register("C00000001", "JKT01",
                new Customer.NationalIdData("v1:cipher", "hash", "0001"),
                profile("Budi Santoso", "081234567890"));
        ReflectionTestUtils.setField(customer, "createdBy", createdBy);
        return customer;
    }

    @Test
    void verifikasiOlehOrangLainBerhasil() {
        Customer customer = newCustomer("analis.dev");

        customer.verifyKyc("admin.dev", NOW, "Dokumen sesuai");

        assertThat(customer.getKycStatus()).isEqualTo(KycStatus.VERIFIED);
        assertThat(customer.getKycDecidedBy()).isEqualTo("admin.dev");
        assertThat(customer.getKycDecidedAt()).isEqualTo(NOW);
        assertThat(customer.getKycNote()).isEqualTo("Dokumen sesuai");
    }

    @Test
    void verifikasiOlehPembuatDataDitolak() {
        Customer customer = newCustomer("analis.dev");

        assertThatThrownBy(() -> customer.verifyKyc("analis.dev", NOW, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("empat mata");
        assertThat(customer.getKycStatus()).isEqualTo(KycStatus.PENDING);
    }

    @Test
    void verifikasiUlangDitolak() {
        Customer customer = newCustomer("analis.dev");
        customer.verifyKyc("admin.dev", NOW, null);

        assertThatThrownBy(() -> customer.verifyKyc("admin.dev", NOW, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("sudah terverifikasi");
    }

    @Test
    void penolakanWajibMenyebutAlasan() {
        Customer customer = newCustomer("analis.dev");

        assertThatThrownBy(() -> customer.rejectKyc("admin.dev", NOW, "  "))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Alasan");
    }

    @Test
    void perubahanDataIdentitasMengembalikanKycKePending() {
        Customer customer = newCustomer("analis.dev");
        customer.verifyKyc("admin.dev", NOW, "OK");

        boolean direset = customer.updateProfile(profile("Budi Santoso Baru", "081234567890"));

        assertThat(direset).isTrue();
        assertThat(customer.getKycStatus()).isEqualTo(KycStatus.PENDING);
        assertThat(customer.getKycDecidedBy()).isNull();
    }

    @Test
    void perubahanDataKontakTidakMengubahKyc() {
        Customer customer = newCustomer("analis.dev");
        customer.verifyKyc("admin.dev", NOW, "OK");

        boolean direset = customer.updateProfile(profile("Budi Santoso", "089999999999"));

        assertThat(direset).isFalse();
        assertThat(customer.getKycStatus()).isEqualTo(KycStatus.VERIFIED);
        assertThat(customer.getPhone()).isEqualTo("089999999999");
    }
}