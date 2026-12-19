package com.lms.common.money;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;
import org.junit.jupiter.api.Test;

class MoneyTest {

    private static final Currency USD = Currency.getInstance("USD");

    @Test
    void menormalkanSkalaMenjadiDuaDesimal() {
        assertThat(Money.idr("1000").amount().toPlainString()).isEqualTo("1000.00");
        assertThat(Money.idr(5).amount().toPlainString()).isEqualTo("5.00");
    }

    @Test
    void duaNilaiSamaDenganSkalaBerbedaDianggapSetara() {
        assertThat(Money.idr("10")).isEqualTo(Money.idr("10.00"));
    }

    @Test
    void menolakLebihDariDuaDesimalTanpaPembulatanEksplisit() {
        assertThatThrownBy(() -> Money.idr("10.005"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Money.rounded");
    }

    @Test
    void membulatkanSecaraEksplisit() {
        Money hasil = Money.rounded(new BigDecimal("10.005"), Money.IDR, RoundingMode.HALF_UP);
        assertThat(hasil).isEqualTo(Money.idr("10.01"));
    }

    @Test
    void menjumlahkanDanMengurangkan() {
        Money a = Money.idr("1500000.50");
        Money b = Money.idr("500000.25");
        assertThat(a.plus(b)).isEqualTo(Money.idr("2000000.75"));
        assertThat(a.minus(b)).isEqualTo(Money.idr("1000000.25"));
    }

    @Test
    void menolakOperasiAntarMataUangBerbeda() {
        Money idr = Money.idr(100);
        Money usd = Money.of(BigDecimal.TEN, USD);
        assertThatThrownBy(() -> idr.plus(usd)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Mata uang berbeda");
        assertThatThrownBy(() -> idr.compareTo(usd)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void mengalikanDenganPembulatanYangDiminta() {
        assertThat(Money.idr("1000000").multiply(new BigDecimal("0.015"), RoundingMode.HALF_UP))
                .isEqualTo(Money.idr("15000.00"));
        assertThat(Money.idr("100").multiply(new BigDecimal("0.3333"), RoundingMode.HALF_UP))
                .isEqualTo(Money.idr("33.33"));
    }

    @Test
    void membandingkanNilai() {
        assertThat(Money.idr(10).isLessThan(Money.idr(20))).isTrue();
        assertThat(Money.idr(20).isGreaterThan(Money.idr(10))).isTrue();
        assertThat(Money.zeroIdr().isZero()).isTrue();
        assertThat(Money.idr(1).isPositive()).isTrue();
        assertThat(Money.idr(-1).isNegative()).isTrue();
    }

    @Test
    void membagiTanpaKehilanganSatuSatuanTerkecil() {
        Money total = Money.idr("100.00");
        List<Money> bagian = total.allocate(3);

        assertThat(bagian).containsExactly(Money.idr("33.34"), Money.idr("33.33"), Money.idr("33.33"));
        assertThat(bagian.stream().reduce(Money.zeroIdr(), Money::plus)).isEqualTo(total);
    }

    @Test
    void membagiJumlahNegatifTanpaKehilanganSatuanTerkecil() {
        Money total = Money.idr("-100.00");
        List<Money> bagian = total.allocate(3);

        assertThat(bagian).containsExactly(Money.idr("-33.34"), Money.idr("-33.33"), Money.idr("-33.33"));
        assertThat(bagian.stream().reduce(Money.zeroIdr(), Money::plus)).isEqualTo(total);
    }

    @Test
    void menolakPembagianKurangDariSatuBagian() {
        assertThatThrownBy(() -> Money.idr(10).allocate(0)).isInstanceOf(IllegalArgumentException.class);
    }
}