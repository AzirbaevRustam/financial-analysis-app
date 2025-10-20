package com.skillbox.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Data
@NoArgsConstructor
public final class CurrencyUtils {
    private static final int DEFAULT_SCALE = 2;
    private static final RoundingMode DEFAULT_ROUNDING = RoundingMode.HALF_UP;

    public static BigDecimal round(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.setScale(DEFAULT_SCALE, DEFAULT_ROUNDING);
    }

    public static BigDecimal convertCurrency(BigDecimal amount, BigDecimal exchangeRate) {
        if (amount == null || exchangeRate == null) {
            return null;
        }
        BigDecimal result = amount.multiply(exchangeRate);
        return round(result);
    }

    public static BigDecimal calculateTax(BigDecimal amount, BigDecimal taxRate) {
        if (amount == null || taxRate == null) {
            return null;
        }
        BigDecimal tax = amount.multiply(taxRate);
        return round(tax);
    }

    public static String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        BigDecimal rounded = round(amount);
        return String.format("%.2f", rounded).replace(",", ".");
    }

    public static void validateAmountRange(BigDecimal minAmount, BigDecimal maxAmount) {
        if (minAmount != null && maxAmount != null && minAmount.compareTo(maxAmount) > 0) {
            throw new IllegalArgumentException("Минимальная сумма не может быть больше максимальной");
        }
    }
}