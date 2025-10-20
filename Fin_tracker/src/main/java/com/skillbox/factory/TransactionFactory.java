package com.skillbox.factory;

import com.skillbox.data.model.RecurrencePattern;
import com.skillbox.data.model.Transaction;
import com.skillbox.data.transactions.*;
import com.skillbox.exception.DataAccessException;
import com.skillbox.util.DateTimeUtils;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@NoArgsConstructor
public final class TransactionFactory {

    public static Transaction createTransaction(String[] parts) {
        if (parts == null || parts.length < 6) {
            throw new DataAccessException("Недостаточно данных для создания транзакции");
        }

        try {
            String transactionType = parts[5].trim();

            int accountId = Integer.parseInt(parts[0].trim());
            int transactionId = Integer.parseInt(parts[1].trim());
            LocalDateTime date = DateTimeUtils.parseIsoDateTime(parts[2].trim());
            String category = parts[3].trim();
            BigDecimal amount = new BigDecimal(parts[4].trim());

            return switch (transactionType) {
                case "Regular" -> createRegularTransaction(accountId, transactionId, date, category, amount, parts);
                case "Taxable" -> createTaxableTransaction(accountId, transactionId, date, category, amount, parts);
                case "Recurrent" -> createRecurrentTransaction(accountId, transactionId, date, category, amount, parts);
                case "ForeignCurrency" ->
                        createForeignCurrencyTransaction(accountId, transactionId, date, category, amount, parts);
                case "Commentable" ->
                        createCommentableTransaction(accountId, transactionId, date, category, amount, parts);
                default -> throw new DataAccessException("Неизвестный тип транзакции: " + transactionType);
            };

        } catch (NumberFormatException e) {
            throw new DataAccessException("Ошибка парсинга числовых данных транзакции", e);
        } catch (IllegalArgumentException e) {
            throw new DataAccessException("Ошибка парсинга данных транзакции", e);
        }
    }

    private static Transaction createCommentableTransaction(int accountId, int transactionId,
                                                            LocalDateTime date, String category,
                                                            BigDecimal amount, String[] parts) {
        if (parts.length < 7) {
            throw new DataAccessException("Неверное количество полей для Commentable транзакции");
        }

        String[] comments = parts[6].split(";");
        List<String> commentList = Arrays.stream(comments)
                .map(String::trim)
                .filter(comment -> !comment.isEmpty())
                .collect(Collectors.toList());

        return new CommentableTransaction(accountId, transactionId, date, category, amount, commentList);
    }

    private static Transaction createForeignCurrencyTransaction(int accountId, int transactionId,
                                                                LocalDateTime date, String category,
                                                                BigDecimal amount, String[] parts) {
        if (parts.length != 7) {
            throw new DataAccessException("Неверное количество полей для ForeignCurrency транзакции");
        }
        BigDecimal exchangeRate = new BigDecimal(parts[6].trim());
        return new ForeignCurrencyTransaction(accountId, transactionId, date, category, amount, exchangeRate);
    }

    private static Transaction createRecurrentTransaction(int accountId, int transactionId,
                                                          LocalDateTime date, String category,
                                                          BigDecimal amount, String[] parts) {
        if (parts.length != 7) {
            throw new DataAccessException("Неверное количество полей для Recurrent транзакции");
        }

        String[] recurrentData = parts[6].split(";");
        if (recurrentData.length != 2) {
            throw new DataAccessException("Неверный формат данных для Recurrent транзакции");
        }

        String patternStr = recurrentData[0].trim();
        int repetitions = Integer.parseInt(recurrentData[1].trim());

        RecurrencePattern pattern = RecurrencePattern.of(patternStr);
        if (pattern == null) {
            throw new DataAccessException("Неизвестный паттерн повторения: " + patternStr);
        }
        return new RecurringTransaction(accountId, transactionId, date, category, amount, pattern, repetitions);
    }

    private static Transaction createTaxableTransaction(int accountId, int transactionId, LocalDateTime date, String category, BigDecimal amount, String[] parts) {
        if (parts.length !=7){
            throw new DataAccessException("Неверное количество полей для Taxable транзакции");
        }
        BigDecimal taxRate = new BigDecimal(parts[6].trim());
        return new TaxableTransaction(accountId, transactionId, date, category, amount, taxRate);
    }

    private static Transaction createRegularTransaction(int accountId, int transactionId, LocalDateTime date, String category, BigDecimal amount, String[] parts) {
        if (parts.length != 6) {
            throw new DataAccessException("Неверное количество полей для Regular транзакции");
        }
        return new RegularTransaction(accountId, transactionId, date, category, amount);
    }
}
