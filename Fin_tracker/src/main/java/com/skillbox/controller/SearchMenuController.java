package com.skillbox.controller;

import com.skillbox.controller.dto.TransactionFilterDto;
import com.skillbox.controller.option.SearchOption;
import com.skillbox.util.CurrencyUtils;
import com.skillbox.util.DateTimeUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Консольный контроллер для управления навигацией по функционалу поиска транзакций.
 */
public class SearchMenuController extends AbstractMenuController<SearchOption> {

    public SearchMenuController() {
        super(SearchOption.class, "Выберите способ поиска транзакции");
    }

    public TransactionFilterDto getTransactionFilter() {
        TransactionFilterDto filter = new TransactionFilterDto();
        while (true) {
            SearchOption option = selectMenu();
            switch (option) {
                case EXIT:
                    System.out.println("Возврат в главное меню с сохранением фильтров");
                    return filter;
                case ALL_TRANSACTION:
                    System.out.println("Все фильтры сброшены");
                    return new TransactionFilterDto();
                case SEARCH_BY_CATEGORY:
                    filter = inputCategory(filter);
                    break;
                case SEARCH_BY_DATES:
                    filter = inputDates(filter);
                    break;
                case SEARCH_BY_AMOUNT:
                    filter = inputAmount(filter);
                    break;
                case SEARCH_BY_COMMENT:
                    filter = inputComment(filter);
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + option);
            }
        }
    }

    private TransactionFilterDto inputComment(TransactionFilterDto filter) {
        String input = readLine("Введите комментарий или его часть (Enter - для поиска всех комментариев): ");

        if (input.isEmpty()) {
            filter.setCommentFilter(null);
            System.out.println("✓ Фильтр по комментариям отключен");
        } else {
            filter.setCommentFilter(input);
            System.out.println("✓ Установлен фильтр по комментариям: '" + input + "'");
        }

        return filter;
    }

    private TransactionFilterDto inputAmount(TransactionFilterDto filter) {
        // Минимальная сумма
        String minInput = readLine("Введите минимальную сумму (Enter - не ограничивать): ");
        if (!minInput.isEmpty()) {
            try {
                BigDecimal minAmount = new BigDecimal(minInput);
                filter.setMinAmount(minAmount);
                System.out.println("✓ Минимальная сумма установлена: " + CurrencyUtils.formatAmount(minAmount));
            } catch (NumberFormatException e) {
                System.err.println("✗ Неверный формат числа! Используйте числовой формат (например: 100.50 или -50)");
                return filter;
            }
        } else {
            filter.setMinAmount(null);
            System.out.println("✓ Ограничение по минимальной сумме снято");
        }

        // Максимальная сумма
        String maxInput = readLine("Введите максимальную сумму (Enter - не ограничивать): ");
        if (!maxInput.isEmpty()) {
            try {
                BigDecimal maxAmount = new BigDecimal(maxInput);
                filter.setMaxAmount(maxAmount);
                System.out.println("✓ Максимальная сумма установлена: " + CurrencyUtils.formatAmount(maxAmount));

                // Проверка валидности диапазона
                try {
                    CurrencyUtils.validateAmountRange(filter.getMinAmount(), filter.getMaxAmount());
                } catch (IllegalArgumentException e) {
                    System.err.println("⚠ Предупреждение: " + e.getMessage());
                }

            } catch (NumberFormatException e) {
                System.err.println("✗ Неверный формат числа! Используйте числовой формат (например: 100.50 или -50)");
            }
        } else {
            filter.setMaxAmount(null);
            System.out.println("✓ Ограничение по максимальной сумме снято");
        }

        return filter;
    }

    private TransactionFilterDto inputDates(TransactionFilterDto filter) {
        System.out.println("=== Установка диапазона дат ===");
        System.out.println("Формат даты: ГГГГ-ММ-ДД (например: 2023-01-01)");

        // Начальная дата
        boolean startDateSet = false;
        while (!startDateSet) {
            String startInput = readLine("Введите начальную дату (Enter - не ограничивать): ");
            if (startInput.isEmpty()) {
                filter.setStartDate(null);
                System.out.println("✓ Ограничение по начальной дате снято");
                startDateSet = true;
            } else {
                try {
                    LocalDate startDate = DateTimeUtils.parseDate(startInput);
                    filter.setStartDate(startDate);
                    System.out.println("✓ Начальная дата установлена: " + DateTimeUtils.formatDisplayDate(startDate));
                    startDateSet = true;
                } catch (IllegalArgumentException e) {
                    System.err.println("✗ " + e.getMessage());
                    System.err.println("Попробуйте еще раз. Формат: ГГГГ-ММ-ДД (например: 2023-01-01)");
                }
            }
        }

        // Конечная дата
        boolean endDateSet = false;
        while (!endDateSet) {
            String endInput = readLine("Введите конечную дату (Enter - не ограничивать): ");
            if (endInput.isEmpty()) {
                filter.setEndDate(null);
                System.out.println("✓ Ограничение по конечной дате снято");
                endDateSet = true;
            } else {
                try {
                    LocalDate endDate = DateTimeUtils.parseDate(endInput);
                    filter.setEndDate(endDate);
                    System.out.println("✓ Конечная дата установлена: " + DateTimeUtils.formatDisplayDate(endDate));

                    // Проверка валидности диапазона
                    try {
                        DateTimeUtils.validateDateRange(filter.getStartDate(), filter.getEndDate());
                        System.out.println("✓ Диапазон дат корректен");
                    } catch (IllegalArgumentException e) {
                        System.err.println("⚠ Предупреждение: " + e.getMessage());
                    }
                    endDateSet = true;

                } catch (IllegalArgumentException e) {
                    System.err.println("✗ " + e.getMessage());
                    System.err.println("Попробуйте еще раз. Формат: ГГГГ-ММ-ДД (например: 2023-01-31)");
                }
            }
        }

        System.out.println("=== Диапазон дат установлен ===");
        return filter;
    }

    private TransactionFilterDto inputCategory(TransactionFilterDto filter) {
        String input = readLine("Введите категорию (Enter - поиск по всем категориям): ");

        if (input.isEmpty()) {
            filter.setCategoryFilter(null);
            System.out.println("✓ Фильтр по категории отключен");
        } else {
            filter.setCategoryFilter(input);
            System.out.println("✓ Установлен фильтр по категории: '" + input + "'");
        }

        return filter;
    }
}