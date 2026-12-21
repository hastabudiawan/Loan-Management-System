package com.lms.masterdata.domain;

import com.lms.common.error.BusinessException;
import com.lms.common.error.CommonErrorCode;
import com.lms.common.money.Money;
import com.lms.masterdata.api.InterestMethod;
import java.math.BigDecimal;

/**
 * Ketentuan sebuah produk pinjaman. Aturan bisnisnya diperiksa saat objek dibuat, sehingga
 * ketentuan yang tidak masuk akal tidak mungkin ada.
 */
public record ProductTerms(
        String name,
        String description,
        InterestMethod interestMethod,
        BigDecimal annualInterestRate,
        Money minAmount,
        Money maxAmount,
        int minTenorMonths,
        int maxTenorMonths,
        BigDecimal adminFeePercent,
        Money fixedFee,
        BigDecimal penaltyRatePerDay,
        int graceDays,
        boolean collateralRequired,
        boolean active) {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public ProductTerms {
        require(name != null && !name.isBlank(), "Nama produk wajib diisi");
        require(interestMethod != null, "Metode bunga wajib dipilih");
        requirePercent(annualInterestRate, "Suku bunga tahunan");
        requirePercent(adminFeePercent, "Persentase biaya admin");
        requirePercent(penaltyRatePerDay, "Denda per hari");
        require(minAmount != null && minAmount.isPositive(), "Plafon minimum harus lebih dari 0");
        require(maxAmount != null && !maxAmount.isLessThan(minAmount),
                "Plafon maksimum tidak boleh lebih kecil dari plafon minimum");
        require(minTenorMonths > 0, "Tenor minimum harus lebih dari 0 bulan");
        require(maxTenorMonths >= minTenorMonths, "Tenor maksimum tidak boleh lebih kecil dari tenor minimum");
        require(fixedFee != null && !fixedFee.isNegative(), "Biaya tetap tidak boleh negatif");
        require(graceDays >= 0, "Masa tenggang tidak boleh negatif");
        name = name.trim();
        description = description == null || description.isBlank() ? null : description.trim();
    }

    /** Ringkasan ketentuan untuk jejak audit (tanpa data pribadi). */
    public String summary() {
        return "metode=" + interestMethod
                + ", bunga=" + annualInterestRate.toPlainString() + "%/thn"
                + ", plafon=" + minAmount.amount().toPlainString() + "-" + maxAmount.amount().toPlainString()
                + ", tenor=" + minTenorMonths + "-" + maxTenorMonths + " bln"
                + ", biayaAdmin=" + adminFeePercent.toPlainString() + "%+" + fixedFee.amount().toPlainString()
                + ", denda=" + penaltyRatePerDay.toPlainString() + "%/hari"
                + ", masaTenggang=" + graceDays + " hari"
                + ", agunanWajib=" + collateralRequired
                + ", aktif=" + active;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new BusinessException(CommonErrorCode.BUSINESS_RULE_VIOLATION, message);
        }
    }

    private static void requirePercent(BigDecimal value, String label) {
        require(value != null && value.signum() >= 0 && value.compareTo(HUNDRED) <= 0,
                label + " harus antara 0 dan 100 persen");
    }
}