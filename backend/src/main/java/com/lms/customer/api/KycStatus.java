package com.lms.customer.api;

public enum KycStatus {
    /** Belum diverifikasi, atau perlu diverifikasi ulang setelah data identitas berubah. */
    PENDING,
    VERIFIED,
    REJECTED
}