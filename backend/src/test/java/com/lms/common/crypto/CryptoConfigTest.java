package com.lms.common.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class CryptoConfigTest {

    private static String base64Key(int fill, int length) {
        byte[] key = new byte[length];
        Arrays.fill(key, (byte) fill);
        return Base64.getEncoder().encodeToString(key);
    }

    @Test
    void kunciValidDiterima() {
        assertThat(CryptoConfig.decodeKey(base64Key(1, 32), "lms.security.data-key")).hasSize(32);
    }

    @Test
    void kunciKosongDitolakDenganPetunjukPembuatan() {
        assertThatThrownBy(() -> CryptoConfig.decodeKey(" ", "lms.security.data-key"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("lms.security.data-key")
                .hasMessageContaining("openssl");
    }

    @Test
    void bukanBase64Ditolak() {
        assertThatThrownBy(() -> CryptoConfig.decodeKey("###", "lms.security.data-key"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Base64");
    }

    @Test
    void panjangSelain32ByteDitolak() {
        assertThatThrownBy(() -> CryptoConfig.decodeKey(base64Key(1, 16), "lms.security.data-key"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 byte");
    }

    @Test
    void kunciIndeksHarusBerbedaDariKunciEnkripsi() {
        String sama = base64Key(1, 32);

        assertThatThrownBy(() -> new CryptoConfig().blindIndex(new CryptoProperties(sama, sama)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("berbeda");
    }
}