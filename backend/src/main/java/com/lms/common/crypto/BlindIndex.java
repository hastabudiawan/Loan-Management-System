package com.lms.common.crypto;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Indeks buta: HMAC-SHA256 dari sebuah nilai. Nilai yang sama selalu menghasilkan hash yang sama,
 * sehingga bisa dicari dan dijaga unik tanpa menyimpan nilai aslinya. Hanya cocok untuk pencarian persis.
 */
public class BlindIndex {

    private final SecretKeySpec key;

    public BlindIndex(byte[] keyBytes) {
        if (keyBytes == null || keyBytes.length != 32) {
            throw new IllegalArgumentException("Kunci indeks harus 32 byte (256 bit)");
        }
        this.key = new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    public String hash(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(key);
            return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Gagal menghitung indeks buta", e);
        }
    }
}