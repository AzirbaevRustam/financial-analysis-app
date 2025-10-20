package com.skillbox.data.transactions;

import com.skillbox.data.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RegularTransaction extends Transaction {
    public RegularTransaction(int accountId, int transactionId,
                              LocalDateTime dateTime, String category, BigDecimal amount) {
        super(accountId, transactionId, dateTime, category, amount, "Regular");
    }

    @Override
    public BigDecimal getFinalAmount() {
        return getAmount();
    }
}
