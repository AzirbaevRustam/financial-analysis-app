package com.skillbox.controller;

import com.skillbox.controller.option.MenuOption;
import com.skillbox.controller.option.OptionUtils;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Абстрактный класс контроллеров. Содержит общий функционал вывода меню и получения ввода пользователя
 */
public abstract class AbstractMenuController<E extends Enum<E> & MenuOption> {

    protected final Scanner scanner;
    private final Set<Integer> numOptions;
    private final String description;
    private final String menu;
    private final Class<E> options;

    protected AbstractMenuController(Class<E> options, String description) {
        this.options = options;
        this.menu = toMenu(options);
        this.numOptions = Arrays.stream(options.getEnumConstants())
                .map(MenuOption::getOption)
                .collect(Collectors.toSet());
        this.description = description;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Выводит меню и ждет ввод пользователя.
     *
     * @return выбранную опцию пункта меню
     */
    protected E selectMenu() {
        int option = -1;

        while (true) {
            System.out.println(description);
            System.out.println(menu);
            System.out.print("Введите нужную опцию и нажмите Enter: ");

            try {
                String input = scanner.nextLine().trim();
                option = Integer.parseInt(input);

                if (numOptions.contains(option)) {
                    break;
                }
                System.err.println("Выбрана неверная опция: " + option + "!\n"
                                   + "Попробуйте заново.\n");
            } catch (NumberFormatException e) {
                System.err.println("Неверный формат числа! Введите цифру.\n");
            }
        }
        return OptionUtils.of(options, option);
    }

    /**
     * Возвращает строковое представление меню.
     *
     * @param enumClass класс перечисления.
     * @return строковое представление
     */
    private String toMenu(Class<E> enumClass) {
        return Arrays.stream(enumClass.getEnumConstants())
                .sorted(Comparator.comparingInt(MenuOption::getOption))
                .map(MenuOption::toStringRepresentation)
                .collect(Collectors.joining(System.lineSeparator(), System.lineSeparator(), System.lineSeparator()));
    }

    /**
     * Читает строку ввода от пользователя.
     */
    protected String readLine() {
        return scanner.nextLine().trim();
    }

    /**
     * Читает строку ввода с приглашением.
     */
    protected String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}