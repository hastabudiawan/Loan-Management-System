package com.lms.common.money;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

/**
 * Nilai uang dengan skala tetap 2 desimal. Tidak pernah membulatkan secara implisit.
 */
public record Money(BigDecimal amount, Currency currency) implements Comparable<Money> {

    public static final int SCALE = 2;
    public static final Currency IDR = Currency.getInstance("IDR");

    public Money {
        Objects.requireNonNull(amount, "amount wajib diisi");
        Objects.requireNonNull(currency, "currency wajib diisi");
        try {
            amount = amount.setScale(SCALE, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Nilai uang punya lebih dari " + SCALE + " desimal: " + amount.toPlainString()
                            + ". Bulatkan secara eksplisit lewat Money.rounded(...)", e);
        }
    }

    public static Money of(BigDecimal amount, Currency currency) {
        return new Money(amount, currency);
    }

    public static Money idr(String amount) {
        return new Money(new BigDecimal(amount), IDR);
    }

    public static Money idr(long amount) {
        return new Money(BigDecimal.valueOf(amount), IDR);
    }

    /** Pembulatan eksplisit: pemanggil wajib menyebut modenya. */
    public static Money rounded(BigDecimal amount, Currency currency, RoundingMode mode) {
        Objects.requireNonNull(amount, "amount wajib diisi");
        Objects.requireNonNull(mode, "mode pembulatan wajib diisi");
        return new Money(amount.setScale(SCALE, mode), currency);
    }

    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public static Money zeroIdr() {
        return zero(IDR);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public Money negate() {
        return new Money(amount.negate(), currency);
    }

    public Money abs() {
        return new Money(amount.abs(), currency);
    }

    /** Mengalikan dengan faktor (misalnya persentase) dan membulatkan sesuai mode yang diminta. */
    public Money multiply(BigDecimal factor, RoundingMode mode) {
        Objects.requireNonNull(factor, "factor wajib diisi");
        return rounded(amount.multiply(factor), currency, mode);
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    public boolean isNegative() {
        return amount.signum() < 0;
    }

    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0;
    }

    public boolean isLessThan(Money other) {
        return compareTo(other) < 0;
    }

    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return amount.compareTo(other.amount);
    }

    /**
     * Membagi jumlah menjadi {@code parts} bagian. Selisih pembulatan dibagikan satu satuan terkecil
     * ke bagian-bagian pertama, sehingga jumlah semua bagian selalu sama dengan jumlah awal.
     */
    public List<Money> allocate(int parts) {
        if (parts < 1) {
            throw new IllegalArgumentException("Jumlah bagian harus minimal 1");
        }
        BigInteger[] qr = amount.unscaledValue().divideAndRemainder(BigInteger.valueOf(parts));
        BigInteger base = qr[0];
        int remainder = qr[1].intValueExact();
        int sign = Integer.signum(remainder);
        int extra = Math.abs(remainder);

        List<Money> result = new ArrayList<>(parts);
        for (int i = 0; i < parts; i++) {
            BigInteger units = i < extra ? base.add(BigInteger.valueOf(sign)) : base;
            result.add(new Money(new BigDecimal(units, SCALE), currency));
        }
        return List.copyOf(result);
    }

    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "other wajib diisi");
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Mata uang berbeda: " + currency.getCurrencyCode() + " dan " + other.currency.getCurrencyCode());
        }
    }

    @Override
    public String toString() {
        return currency.getCurrencyCode() + " " + amount.toPlainString();
    }
}