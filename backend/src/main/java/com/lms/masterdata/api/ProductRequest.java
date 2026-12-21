package com.lms.masterdata.api;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Permintaan membuat atau mengubah produk. Memperbarui berarti mengganti seluruh ketentuan produk.
 * Field opsional yang tidak dikirim memakai nilai bawaan: biaya, denda, dan masa tenggang 0,
 * agunan tidak wajib, dan produk aktif. {@code code} wajib saat membuat dan tidak dapat diubah.
 * {@code version} wajib saat memperbarui.
 */
public record ProductRequest(
        @Pattern(regexp = "^[A-Z0-9_-]{2,30}$",
                message = "Kode produk: 2-30 karakter huruf besar, angka, _ atau -") String code,
        @NotBlank @Size(max = 200) String name,
        @Size(max = 1000) String description,
        @NotNull InterestMethod interestMethod,
        @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 6) BigDecimal annualInterestRate,
        @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal minAmount,
        @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal maxAmount,
        @NotNull @Min(1) Integer minTenorMonths,
        @NotNull @Min(1) Integer maxTenorMonths,
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 6) BigDecimal adminFeePercent,
        @DecimalMin("0") @Digits(integer = 17, fraction = 2) BigDecimal fixedFee,
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 6) BigDecimal penaltyRatePerDay,
        @Min(0) Integer graceDays,
        Boolean collateralRequired,
        Boolean active,
        Long version) {
}