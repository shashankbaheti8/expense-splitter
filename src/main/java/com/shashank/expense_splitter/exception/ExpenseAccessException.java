package com.shashank.expense_splitter.exception;

public class ExpenseAccessException extends RuntimeException {

    public ExpenseAccessException() {
        super("Only the person who added this expense or a group admin can change it");
    }
}
