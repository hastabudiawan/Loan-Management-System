package com.lms.common.crypto;

import java.util.Arrays;
import java.util.Base64;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Membuat FieldCipher dan BlindIndex. Aplikasi gagal start bila kuncinya belum diatur atau tidak valid. */
@Configuration
@EnableConfigurationProperties(CryptoProperties.class)
public class CryptoConfig {

    @Bean
    public FieldCipher fieldCipher(CryptoProperties properties) {
        return new FieldCipher(decodeKey(properties.dataKey(), "lms.security.data-key"));
    }

    @Bean
    public BlindIndex blindIndex(CryptoProperties properties) {
        byte[] dataKey = decodeKey(properties.dataKey(), "lms.security.data-key");
        byte[] hashKey = decodeKey(properties.hashKey(), "lms.security.hash-key");
        if (Arrays.equals(dataKey, hashKey)) {
            throw new IllegalStateException("lms.security.hash-key harus berbeda dari lms.security.data-key");
        }
        return new BlindIndex(hashKey);
    }

    static byte[] decodeKey(String base64, String propertyName) {
        if (base64 == null || base64.isBlank()) {
            throw new IllegalStateException(propertyName + " belum diatur. Buat dengan: openssl rand -base64 32");
        }
        byte[] key;
        try {
            key = Base64.getDecoder().decode(base64.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(propertyName + " bukan Base64 yang valid", e);
        }
        if (key.length != 32) {
            throw new IllegalStateException(
                    propertyName + " harus 32 byte (256 bit), ditemukan " + key.length + " byte");
        }
        return key;
    }
}