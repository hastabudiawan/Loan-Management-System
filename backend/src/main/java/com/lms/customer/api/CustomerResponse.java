package com.lms.customer.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Detail nasabah. NIK dan NPWP selalu disamarkan. */
public record CustomerResponse(
        UUID id,
        Long version,
        String customerNumber,
        String nationalIdMasked,
        String fullName,
        String birthPlace,
        LocalDate birthDate,
        String phone,
        String email,
        String address,
        String city,
        String taxIdMasked,
        String occupation,
        String employerName,
        BigDecimal monthlyIncome,
        String branchCode,
        KycStatus kycStatus,
        Instant kycDecidedAt,
        String kycDecidedBy,
        String kycNote,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy) {
}