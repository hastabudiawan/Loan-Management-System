package com.lms.common.crypto;

/** Penyamaran data pribadi untuk ditampilkan: hanya empat digit terakhir yang terlihat. */
public final class PiiMasking {

    private static final String MASK = "************";

    private PiiMasking() {
    }

    public static String mask(String last4) {
        return last4 == null ? null : MASK + last4;
    }
}