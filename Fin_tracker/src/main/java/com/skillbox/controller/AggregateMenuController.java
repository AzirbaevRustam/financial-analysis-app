package com.skillbox.controller;

import com.skillbox.controller.option.AggregateOption;

public class AggregateMenuController extends AbstractMenuController<AggregateOption> {
    public AggregateMenuController() {
        super(AggregateOption.class, "Выберите способ агрегации");
    }

    public AggregateOption selectAggregation() {
        return selectMenu();
    }
}
