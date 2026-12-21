package com.shashank.expense_splitter.exception;

public class ExpenseChangedException extends RuntimeException {

    public static final String MESSAGE =
            "Someone else changed this expense while you were editing it. Open the latest version and try again";

    public ExpenseChangedException() {
        super(MESSAGE);
    }
}
