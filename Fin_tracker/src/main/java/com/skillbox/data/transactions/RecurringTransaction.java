package com.skillbox.data.transactions;

import com.skillbox.data.model.RecurrencePattern;
import com.skillbox.data.model.Recurring;
import com.skillbox.data.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RecurringTransaction extends Transaction implements Recurring {
    private RecurrencePattern pattern;
    private int repetitions;
    private LocalDateTime startDate;

    public RecurringTransaction(int accountId, int transactionId,
                                LocalDateTime dateTime, String category,
                                BigDecimal amount, RecurrencePattern pattern,
                                int repetitions) {
        super(accountId, transactionId, dateTime, category, amount, "Recurrent");
        this.pattern = pattern;
        this.repetitions = repetitions;
        this.startDate = dateTime;
    }

    @Override
    public LocalDateTime getNextOccurrence(LocalDateTime dateTime) {
        return startDate.plus(pattern.getDuration());
    }

    @Override
    public LocalDateTime getPreviousOccurrence(LocalDateTime dateTime) {
        return startDate.minus(pattern.getDuration());
    }

    @Override
    public BigDecimal getTransactionAmount(LocalDateTime dateTime) {
        return getFinalAmount();
    }

    @Override
    public boolean isExecutedBetween(LocalDateTime start, LocalDateTime end) {
        if (start == null && end == null) {
            return true;
        }

        LocalDateTime current = startDate;
        for (int i = 0; i < repetitions; i++) {
            // Проверяем, попадает ли текущее выполнение в диапазон
            boolean afterStart = start == null || !current.isBefore(start);
            boolean beforeEnd = end == null || current.isBefore(end);

            if (afterStart && beforeEnd) {
                return true;
            }

            // Переходим к следующему выполнению
            current = current.plus(pattern.getDuration());

            // Если текущее время уже после конечной даты, выходим
            if (end != null && current.isAfter(end)) {
                break;
            }
        }
        return false;
    }

    @Override
    public BigDecimal getFinalAmount() {
        return getAmount();
    }

    public RecurrencePattern getPattern() {
        return pattern;
    }

    public int getRepetitions() {
        return repetitions;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }
}