package com.skillbox.controller.option;

public enum GroupOption implements MenuOption {
    MONTHS("группировать по месяцам"),
    YEARS("группировать по годам"),
    DAY_OF_WEEK("группировать по дню недели"),
    CATEGORY("группировать по категории"),
    INCOME_EXPENSE("считать доходы и расходы"),
    ACCOUNT_TYPE("группировать по типу счёта"),
    USER_ID("группировать по ID пользователя");

    private final String name;

    GroupOption(String name) {
        this.name = name;
    }

    public static GroupOption of(int option) {
        return OptionUtils.of(GroupOption.class, option);
    }

    @Override
    public int getOption() {
        return ordinal();
    }

    @Override
    public String getName() {
        return this.name;
    }
}