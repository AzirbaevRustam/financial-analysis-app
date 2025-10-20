package com.skillbox.controller;

import com.skillbox.controller.option.GroupOption;

public class GroupMenuController extends AbstractMenuController<GroupOption> {

    public GroupMenuController() {
        super(GroupOption.class, "Выберите способ группировки");
    }

    public GroupOption selectGroup() {
        return selectMenu();
    }
}
