package com.lms.masterdata.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Nilai uang berupa angka dalam rupiah. Modul lain mengubahnya dengan {@code Money.of(nilai, Money.IDR)}. */
public record ProductView(
        UUID id,
        Long version,
        String code,
        String name,
        String description,
        InterestMethod interestMethod,
        BigDecimal annualInterestRate,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        int minTenorMonths,
        int maxTenorMonths,
        BigDecimal adminFeePercent,
        BigDecimal fixedFee,
        BigDecimal penaltyRatePerDay,
        int graceDays,
        boolean collateralRequired,
        boolean active) {
}