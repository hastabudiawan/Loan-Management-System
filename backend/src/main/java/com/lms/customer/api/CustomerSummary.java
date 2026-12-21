package com.lms.customer.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Ringkasan nasabah tanpa data sensitif. Dipakai untuk daftar dan oleh modul lain. */
public record CustomerSummary(
        UUID id,
        String customerNumber,
        String fullName,
        String branchCode,
        KycStatus kycStatus,
        BigDecimal monthlyIncome) {
}