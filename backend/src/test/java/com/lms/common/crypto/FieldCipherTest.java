package com.lms.common.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class FieldCipherTest {

    private static final String NIK = "3171234567890001";

    private static byte[] key(int fill) {
        byte[] key = new byte[32];
        Arrays.fill(key, (byte) fill);
        return key;
    }

    private final FieldCipher cipher = new FieldCipher(key(1));

    @Test
    void enkripsiLaluDekripsiMengembalikanTeksAsli() {
        assertThat(cipher.decrypt(cipher.encrypt(NIK))).isEqualTo(NIK);
    }

    @Test
    void hasilEnkripsiBerawalanVersiDanTidakMemuatTeksAsli() {
        assertThat(cipher.encrypt(NIK)).startsWith("v1:").doesNotContain(NIK);
    }

    @Test
    void teksSamaMenghasilkanKeluaranBerbedaKarenaIvAcak() {
        assertThat(cipher.encrypt(NIK)).isNotEqualTo(cipher.encrypt(NIK));
    }

    @Test
    void dataYangDiubahDitolak() {
        String stored = cipher.encrypt("rahasia");
        byte[] bytes = Base64.getDecoder().decode(stored.substring(3));
        bytes[bytes.length - 1] ^= 0x01;
        String tampered = "v1:" + Base64.getEncoder().encodeToString(bytes);

        assertThatThrownBy(() -> cipher.decrypt(tampered)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void kunciSalahDitolak() {
        String stored = cipher.encrypt("rahasia");
        FieldCipher other = new FieldCipher(key(2));

        assertThatThrownBy(() -> other.decrypt(stored)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void nullDiperlakukanSebagaiNull() {
        assertThat(cipher.encrypt(null)).isNull();
        assertThat(cipher.decrypt(null)).isNull();
    }

    @Test
    void kunciHarus32Byte() {
        assertThatThrownBy(() -> new FieldCipher(new byte[16])).isInstanceOf(IllegalArgumentException.class);
    }
}