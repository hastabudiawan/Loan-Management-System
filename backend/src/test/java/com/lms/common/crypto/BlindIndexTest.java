package com.lms.common.crypto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class BlindIndexTest {

    private static byte[] key(int fill) {
        byte[] key = new byte[32];
        Arrays.fill(key, (byte) fill);
        return key;
    }

    @Test
    void nilaiSamaSelaluMenghasilkanHashSamaDenganPanjang64Heksadesimal() {
        BlindIndex index = new BlindIndex(key(1));

        assertThat(index.hash("3171234567890001")).isEqualTo(index.hash("3171234567890001")).hasSize(64);
    }

    @Test
    void nilaiBerbedaMenghasilkanHashBerbeda() {
        BlindIndex index = new BlindIndex(key(1));

        assertThat(index.hash("3171234567890001")).isNotEqualTo(index.hash("3171234567890002"));
    }

    @Test
    void kunciBerbedaMenghasilkanHashBerbeda() {
        assertThat(new BlindIndex(key(1)).hash("3171234567890001"))
                .isNotEqualTo(new BlindIndex(key(2)).hash("3171234567890001"));
    }
}