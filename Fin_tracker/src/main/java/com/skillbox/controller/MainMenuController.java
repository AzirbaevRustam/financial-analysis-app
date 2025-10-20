package com.skillbox.controller;

import com.skillbox.controller.dto.TransactionFilterDto;
import com.skillbox.controller.option.AggregateOption;
import com.skillbox.controller.option.GroupOption;
import com.skillbox.controller.option.MainMenuOption;
import com.skillbox.data.model.Analytic;
import com.skillbox.data.repository.AnalyticRepository;
import com.skillbox.service.TransactionService;

/**
 * Консольный контроллер для управления навигацией по главному меню.
 */
public class MainMenuController extends AbstractMenuController<MainMenuOption> {

    private final TransactionService transactionService;
    private final AnalyticRepository saver;
    private final SearchMenuController searchMenuController;
    private final GroupMenuController groupMenuController;
    private final AggregateMenuController aggregateMenuController;

    public MainMenuController(TransactionService transactionService, AnalyticRepository saver,
                              GroupMenuController groupMenuController, AggregateMenuController aggregateMenuController) {
        super(MainMenuOption.class, "Анализ финансов");
        this.transactionService = transactionService;
        this.saver = saver;
        this.groupMenuController = groupMenuController;
        this.aggregateMenuController = aggregateMenuController;
        this.searchMenuController = new SearchMenuController();
    }

    public void start() {
        System.out.println("=== Приложение 'Анализ финансов' ===");
        goMainMenu();
    }

    private void goMainMenu() {
        TransactionFilterDto transactionFilter = new TransactionFilterDto();
        GroupOption groupOption = null;
        AggregateOption aggregateOption = null;
        Analytic analytics = null;

        while (true) {
            MainMenuOption selectedOption = selectMenu();
            switch (selectedOption) {
                case SEARCH_CRITERIA:
                    transactionFilter = searchMenuController.getTransactionFilter();
                    analytics = null; // Сброс старых результатов при изменении фильтров
                    System.out.println("✓ Критерии поиска установлены");
                    break;
                case GROUP_OPTION:
                    groupOption = groupMenuController.selectGroup();
                    analytics = null; // Сброс старых результатов при изменении группировки
                    if (groupOption != null) {
                        System.out.println("✓ Группировка установлена: " + groupOption.getName());
                    }
                    break;
                case AGGREGATION_METHOD:
                    aggregateOption = aggregateMenuController.selectAggregation();
                    analytics = null; // Сброс старых результатов при изменении агрегации
                    if (aggregateOption != null) {
                        System.out.println("✓ Функция агрегации установлена: " + aggregateOption.getName());
                    }
                    break;
                case CALCULATE_ANALYTICS:
                    try {
                        analytics = transactionService.calculateAnalytics(transactionFilter, groupOption, aggregateOption);
                        if (analytics != null && !analytics.isEmpty()) {
                            System.out.println("\n" + analytics.toFormattedString());
                        } else {
                            System.err.println("Не удалось рассчитать аналитику или нет данных для отображения");
                        }
                    } catch (Exception e) {
                        System.err.println("Ошибка при расчете аналитики: " + e.getMessage());
                        e.printStackTrace();
                    }
                    break;
                case SAVE_ANALYTICS:
                    if (analytics == null) {
                        System.err.println("Необходимо сначала рассчитать аналитику");
                        break;
                    }
                    try {
                        saver.save(analytics);
                        System.out.println("✓ Аналитика успешно сохранена");
                    } catch (Exception e) {
                        System.err.println("Ошибка при сохранении аналитики: " + e.getMessage());
                        e.printStackTrace();
                    }
                    break;
                case EXIT:
                    System.out.println("Выход из приложения...");
                    return;
            }
        }
    }
}