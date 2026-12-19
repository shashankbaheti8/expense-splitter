package com.shashank.expense_splitter.exception;

public class GroupNotFoundException extends RuntimeException {

    public GroupNotFoundException() {
        super("Group not found");
    }
}
