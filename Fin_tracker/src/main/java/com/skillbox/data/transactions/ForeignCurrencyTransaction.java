package com.skillbox.data.transactions;

import com.skillbox.data.model.CurrencyConvertible;
import com.skillbox.data.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ForeignCurrencyTransaction extends Transaction implements CurrencyConvertible {
    private BigDecimal exchangeRate;

    public ForeignCurrencyTransaction(int accountId, int transactionId,
                                      LocalDateTime dateTime, String category,
                                      BigDecimal amount, BigDecimal exchangeRate) {
        super(accountId, transactionId, dateTime, category, amount, "ForeignCurrency");
        this.exchangeRate = exchangeRate;
    }

    @Override
    public BigDecimal convertToBaseCurrency(BigDecimal amount) {
        return amount.multiply(exchangeRate);
    }

    @Override
    public BigDecimal getFinalAmount() {
        return convertToBaseCurrency(getAmount());
    }
}
