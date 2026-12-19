package com.shashank.expense_splitter.exception;

public class NotGroupAdminException extends RuntimeException {

    public NotGroupAdminException() {
        super("Only a group admin can do this");
    }
}
