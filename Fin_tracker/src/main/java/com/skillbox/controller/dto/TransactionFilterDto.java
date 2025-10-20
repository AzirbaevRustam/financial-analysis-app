package com.skillbox.controller.dto;

import com.skillbox.data.model.Commentable;
import com.skillbox.data.model.Recurring;
import com.skillbox.data.model.Transaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;

/**
 * Класс для хранения фильтра по транзакциям.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionFilterDto {

    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private String categoryFilter;
    private String commentFilter;

    /**
     * Создает предикат для фильтрации транзакций по диапазону дат.
     */
    private Predicate<Transaction> datePredicate() {
        return transaction -> {
            LocalDateTime transactionDate = transaction.getDateTime();
            LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() : null;
            LocalDateTime endDateTime = endDate != null ? endDate.plusDays(1).atStartOfDay() : null;

            // Проверка для обычных транзакций
            boolean regularMatch = (startDateTime == null || !transactionDate.isBefore(startDateTime)) &&
                                   (endDateTime == null || transactionDate.isBefore(endDateTime));

            // Проверка для повторяющихся транзакций
            boolean recurringMatch = false;
            if (transaction instanceof Recurring) {
                recurringMatch = ((Recurring) transaction).isExecutedBetween(startDateTime, endDateTime);
            }

            return regularMatch || recurringMatch;
        };
    }

    /**
     * Создает предикат для фильтрации транзакций по комментарию.
     */
    private Predicate<Transaction> commentPredicate() {
        return transaction -> {
            if (commentFilter == null || commentFilter.trim().isEmpty()) {
                return true;
            }

            if (!(transaction instanceof Commentable)) {
                return false;
            }

            Commentable commentableTransaction = (Commentable) transaction;
            List<String> comments = commentableTransaction.getComments();

            String filterLower = commentFilter.toLowerCase();
            return comments.stream()
                    .anyMatch(comment -> comment.toLowerCase().contains(filterLower));
        };
    }

    /**
     * Создает предикат для фильтрации транзакций по диапазону суммы.
     */
    private Predicate<Transaction> amountPredicate() {
        return transaction -> {
            BigDecimal finalAmount = transaction.getFinalAmount();
            boolean minOk = minAmount == null || finalAmount.compareTo(minAmount) >= 0;
            boolean maxOk = maxAmount == null || finalAmount.compareTo(maxAmount) <= 0;
            return minOk && maxOk;
        };
    }

    /**
     * Создает предикат для фильтрации транзакций по категории.
     */
    private Predicate<Transaction> categoryPredicate() {
        return transaction -> {
            if (categoryFilter == null || categoryFilter.trim().isEmpty()) {
                return true;
            } else {
                return categoryFilter.equals(transaction.getCategory());
            }
        };
    }

    /**
     * Собирает предикат для фильтрации транзакции.
     */
    public Predicate<Transaction> buildPredicate() {
        Predicate<Transaction> predicate = categoryPredicate()
                .and(commentPredicate())
                .and(datePredicate())
                .and(amountPredicate());

        return predicate;
    }
}