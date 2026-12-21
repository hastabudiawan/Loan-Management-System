package com.lms.masterdata.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lms.common.error.BusinessException;
import com.lms.common.money.Money;
import com.lms.masterdata.api.InterestMethod;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProductTermsTest {

    private static ProductTerms terms(String rate, String min, String max, int minTenor, int maxTenor,
                                      String fixedFee) {
        return new ProductTerms("Kredit Multiguna", null, InterestMethod.ANNUITY, new BigDecimal(rate),
                Money.idr(min), Money.idr(max), minTenor, maxTenor, new BigDecimal("1"), Money.idr(fixedFee),
                new BigDecimal("0.1"), 3, false, true);
    }

    @Test
    void ketentuanYangMasukAkalDiterima() {
        assertThatCode(() -> terms("12.5", "5000000", "100000000", 6, 36, "50000")).doesNotThrowAnyException();
    }

    @Test
    void sukuBungaDiAtas100PersenDitolak() {
        assertThatThrownBy(() -> terms("100.5", "5000000", "100000000", 6, 36, "0"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Suku bunga tahunan");
    }

    @Test
    void plafonMaksimumLebihKecilDariMinimumDitolak() {
        assertThatThrownBy(() -> terms("12", "100000000", "5000000", 6, 36, "0"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Plafon maksimum");
    }

    @Test
    void tenorMaksimumLebihKecilDariMinimumDitolak() {
        assertThatThrownBy(() -> terms("12", "5000000", "100000000", 12, 6, "0"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Tenor maksimum");
    }

    @Test
    void biayaTetapNegatifDitolak() {
        assertThatThrownBy(() -> terms("12", "5000000", "100000000", 6, 36, "-1"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Biaya tetap");
    }

    @Test
    void namaKosongDitolak() {
        assertThatThrownBy(() -> new ProductTerms(" ", null, InterestMethod.FLAT, BigDecimal.TEN,
                Money.idr(1), Money.idr(2), 1, 2, BigDecimal.ZERO, Money.zeroIdr(), BigDecimal.ZERO, 0, false, true))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Nama produk");
    }

    @Test
    void metodeBungaWajibDipilih() {
        assertThatThrownBy(() -> new ProductTerms("Produk", null, null, BigDecimal.TEN,
                Money.idr(1), Money.idr(2), 1, 2, BigDecimal.ZERO, Money.zeroIdr(), BigDecimal.ZERO, 0, false, true))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Metode bunga");
    }

    @Test
    void ringkasanMemuatKetentuanUtama() {
        String summary = terms("12.5", "5000000", "100000000", 6, 36, "50000").summary();

        assertThat(summary).contains("ANNUITY").contains("12.5%/thn").contains("tenor=6-36 bln");
    }
}