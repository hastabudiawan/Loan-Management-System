package com.lms.common.money;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.math.BigDecimal;

/**
 * Menyimpan Money sebagai angka (numeric 19,2). Sistem saat ini hanya mendukung rupiah,
 * jadi mata uang tidak disimpan dan diasumsikan IDR.
 */
@Converter
public class MoneyAttributeConverter implements AttributeConverter<Money, BigDecimal> {

    @Override
    public BigDecimal convertToDatabaseColumn(Money attribute) {
        if (attribute == null) {
            return null;
        }
        if (!Money.IDR.equals(attribute.currency())) {
            throw new IllegalStateException(
                    "Sistem saat ini hanya mendukung rupiah (IDR), ditemukan " + attribute.currency().getCurrencyCode());
        }
        return attribute.amount();
    }

    @Override
    public Money convertToEntityAttribute(BigDecimal dbData) {
        return dbData == null ? null : Money.of(dbData, Money.IDR);
    }
}