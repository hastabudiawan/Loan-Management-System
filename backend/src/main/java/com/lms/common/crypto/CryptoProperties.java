package com.lms.common.crypto;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "lms.security")
public record CryptoProperties(String dataKey, String hashKey) {
}