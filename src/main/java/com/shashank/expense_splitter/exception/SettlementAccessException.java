package com.shashank.expense_splitter.exception;

public class SettlementAccessException extends RuntimeException {

    public SettlementAccessException() {
        super("Only the payer or the receiver can record or delete this payment");
    }
}
