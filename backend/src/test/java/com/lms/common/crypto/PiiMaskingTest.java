package com.lms.common.crypto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PiiMaskingTest {

    @Test
    void hanyaEmpatDigitTerakhirYangTerlihat() {
        assertThat(PiiMasking.mask("0001")).isEqualTo("************0001");
    }

    @Test
    void nullTetapNull() {
        assertThat(PiiMasking.mask(null)).isNull();
    }
}