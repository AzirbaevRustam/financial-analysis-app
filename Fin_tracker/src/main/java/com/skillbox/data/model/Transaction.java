package com.skillbox.data.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.Month;

/**
 * Абстрактный класс, представляющий собой транзакцию
 */

@Data
@NoArgsConstructor
public abstract class Transaction {
    private int accountId;
    private int transactionId;
    private LocalDateTime dateTime;
    private String category;
    private BigDecimal amount;
    protected String transactionType;

    protected Transaction(int accountId, int transactionId, LocalDateTime dateTime,
                          String category, BigDecimal amount, String transactionType) {
        this.accountId = accountId;
        this.transactionId = transactionId;
        this.dateTime = dateTime;
        this.category = category;
        this.amount = amount;
        this.transactionType = transactionType;
    }

    public abstract BigDecimal getFinalAmount();

    public boolean isIncome() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isExpense() {
        return amount.compareTo(BigDecimal.ZERO) < 0;
    }

    public int getYear() {
        return dateTime.getYear();
    }

    public Month getMonth() {
        return dateTime.getMonth();
    }

    public DayOfWeek getDayOfWeek() {
        return dateTime.getDayOfWeek();
    }
}
