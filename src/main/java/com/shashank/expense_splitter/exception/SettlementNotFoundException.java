package com.shashank.expense_splitter.exception;

public class SettlementNotFoundException extends RuntimeException {

    public SettlementNotFoundException() {
        super("Payment not found");
    }
}
