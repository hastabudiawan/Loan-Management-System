package com.lms.common.money;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class MoneyAttributeConverterTest {

    private final MoneyAttributeConverter converter = new MoneyAttributeConverter();

    @Test
    void mengubahMoneyKeAngkaDanKembali() {
        Money money = Money.idr("1500000.50");

        BigDecimal dbValue = converter.convertToDatabaseColumn(money);

        assertThat(dbValue).isEqualByComparingTo("1500000.50");
        assertThat(converter.convertToEntityAttribute(dbValue)).isEqualTo(money);
    }

    @Test
    void nullTetapNull() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void menolakMataUangSelainRupiah() {
        Money usd = Money.of(BigDecimal.TEN, Currency.getInstance("USD"));

        assertThatThrownBy(() -> converter.convertToDatabaseColumn(usd))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("IDR");
    }
}