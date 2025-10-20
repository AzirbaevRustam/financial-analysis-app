package com.skillbox.service;

import com.skillbox.controller.dto.TransactionFilterDto;
import com.skillbox.controller.option.AggregateOption;
import com.skillbox.controller.option.GroupOption;
import com.skillbox.data.model.*;
import com.skillbox.data.repository.AccountRepository;
import com.skillbox.data.repository.TransactionRepository;
import com.skillbox.exception.AnalyticsException;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@AllArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    @Override
    public Analytic calculateAnalytics(TransactionFilterDto transactionFilter,
                                       GroupOption groupOption,
                                       AggregateOption aggregateOption) {
        try {
            List<Transaction> allTransactions = transactionRepository.readAll();
            List<Account> allAccounts = accountRepository.readAll();

            if (allTransactions.isEmpty()) {
                return new Analytic(transactionFilter, groupOption, aggregateOption, Map.of("Сообщение", "Нет транзакций для анализа"));
            }

            // Создаем маппинг accountId -> Account для быстрого доступа
            Map<Integer, Account> accountMap = allAccounts.stream()
                    .collect(Collectors.toMap(Account::getAccountId, account -> account));

            Predicate<Transaction> filterPredicate = transactionFilter != null ?
                    transactionFilter.buildPredicate() : transaction -> true;

            List<Transaction> filteredTransactions = allTransactions.stream()
                    .filter(filterPredicate)
                    .collect(Collectors.toList());

            if (filteredTransactions.isEmpty()) {
                return new Analytic(transactionFilter, groupOption, aggregateOption,
                        Map.of("Результат", "По заданным фильтрам транзакций не найдено"));
            }

            Function<Transaction, String> grouper = createGrouper(groupOption, accountMap);
            Map<String, Object> results = createResults(filteredTransactions, grouper, aggregateOption);

            return new Analytic(transactionFilter, groupOption, aggregateOption, results);

        } catch (Exception e) {
            throw new AnalyticsException("Ошибка при расчете аналитики: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> createResults(List<Transaction> transactions,
                                              Function<Transaction, String> grouper,
                                              AggregateOption aggregateOption) {
        if (aggregateOption == null) {
            aggregateOption = AggregateOption.SUM;
        }

        switch (aggregateOption) {
            case SUM:
                Map<String, BigDecimal> sumResults = transactions.stream()
                        .collect(Collectors.groupingBy(
                                grouper,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        Transaction::getFinalAmount,
                                        BigDecimal::add
                                )
                        ));
                // Округляем результаты
                Map<String, Object> roundedSumResults = new LinkedHashMap<>();
                sumResults.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry ->
                                roundedSumResults.put(entry.getKey(), roundAmount(entry.getValue())));
                return roundedSumResults;

            case AVERAGE:
                // Для средних значений сначала группируем, потом вычисляем среднее с округлением
                Map<String, List<Transaction>> groupedTransactions = transactions.stream()
                        .collect(Collectors.groupingBy(grouper));

                Map<String, Object> avgResults = new LinkedHashMap<>();
                groupedTransactions.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> {
                            String key = entry.getKey();
                            List<Transaction> groupTransactions = entry.getValue();
                            BigDecimal sum = groupTransactions.stream()
                                    .map(Transaction::getFinalAmount)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                            BigDecimal average = sum.divide(BigDecimal.valueOf(groupTransactions.size()), 4, RoundingMode.HALF_UP);
                            avgResults.put(key, average.doubleValue());
                        });
                return avgResults;

            case COUNT:
                Map<String, Long> countResults = transactions.stream()
                        .collect(Collectors.groupingBy(
                                grouper,
                                Collectors.counting()
                        ));
                Map<String, Object> sortedCountResults = new LinkedHashMap<>();
                countResults.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> sortedCountResults.put(entry.getKey(), entry.getValue()));
                return sortedCountResults;

            default:
                return Collections.emptyMap();
        }
    }

    private Function<Transaction, String> createGrouper(GroupOption groupOption,
                                                        Map<Integer, Account> accountMap) {
        if (groupOption == null) {
            return transaction -> "Все транзакции";
        }

        switch (groupOption) {
            case CATEGORY:
                return Transaction::getCategory;

            case YEARS:
                return transaction -> String.valueOf(transaction.getYear());

            case MONTHS:
                return transaction -> {
                    LocalDateTime date = transaction.getDateTime();
                    return date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
                };

            case DAY_OF_WEEK:
                return transaction -> {
                    return transaction.getDayOfWeek().toString();
                };

            case INCOME_EXPENSE:
                return transaction -> transaction.isIncome() ? "Доход" : "Расход";

            case ACCOUNT_TYPE:
                return transaction -> {
                    Account account = accountMap.get(transaction.getAccountId());
                    if (account != null) {
                        AccountType accountType = account.getAccountType();
                        return switch (accountType) {
                            case CHECKING -> "Текущий счет";
                            case SAVINGS -> "Сберегательный счет";
                            case CREDIT -> "Кредитный счет";
                            default -> "Неизвестный тип счета";
                        };
                    }
                    return "Счет не найден";
                };

            case USER_ID:
                return transaction -> {
                    Account account = accountMap.get(transaction.getAccountId());
                    if (account != null) {
                        return "Пользователь " + account.getUserId();
                    }
                    return "Пользователь не найден";
                };

            default:
                return transaction -> "Все транзакции";
        }
    }

    private BigDecimal roundAmount(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}