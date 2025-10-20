package com.skillbox;

import com.skillbox.controller.AggregateMenuController;
import com.skillbox.controller.GroupMenuController;
import com.skillbox.controller.MainMenuController;
import com.skillbox.data.repository.*;
import com.skillbox.exception.ValidationException;
import com.skillbox.service.TransactionService;
import com.skillbox.service.TransactionServiceImpl;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Application {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        // проверка аргументов командной строки
        if (args.length < 3) {
            throw new ValidationException("Необходимо указать имена файлов для входных данных аккаунтов и транзакций, а также для выходного файла.");
        }

        // имя входного файла с информацией об аккаунтах
        String accountFilename = args[0];
        // имя входного файла с информацией о транзакциях
        String transactionFilename = args[1];
        // имя выходного файла для записи результата
        String outputFilename = args[2];

        // Инициализация репозиториев с переданными именами файлов
        AccountRepository accountReader = new AccountRepositoryData(accountFilename);
        TransactionRepository transactionReader = new TransactionRepositoryData(transactionFilename);
        TransactionService transactionService = new TransactionServiceImpl(transactionReader, accountReader);
        AnalyticRepository saver = new AnalyticRepositoryData(outputFilename);

        // Создание контроллеров
        GroupMenuController groupController = new GroupMenuController();
        AggregateMenuController aggregateController = new AggregateMenuController();

        new MainMenuController(transactionService, saver, groupController, aggregateController).start();
    }
}