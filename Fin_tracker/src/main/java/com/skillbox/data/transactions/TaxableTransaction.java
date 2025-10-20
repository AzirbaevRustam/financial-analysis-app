package com.skillbox.data.transactions;

import com.skillbox.data.model.Taxable;
import com.skillbox.data.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TaxableTransaction extends Transaction implements Taxable {
    private BigDecimal taxRate = BigDecimal.valueOf(0.20);

    public TaxableTransaction(int accountId, int transactionId,
                              LocalDateTime dateTime, String category,
                              BigDecimal amount, BigDecimal taxRate) {
        super(accountId, transactionId, dateTime, category, amount, "Taxable");
        this.taxRate = taxRate;
    }

    @Override
    public BigDecimal calculateTax() {
        return getAmount().multiply(taxRate);
    }

    @Override
    public BigDecimal getFinalAmount() {
        BigDecimal taxAmount = calculateTax();
        return getAmount().subtract(taxAmount);
    }
}
