package com.shashank.expense_splitter.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record SettlementRequest(
        @NotNull(message = "Request ID is required")
        UUID requestId,

        @NotNull(message = "Payer is required")
        Long paidBy,

        @NotNull(message = "Receiver is required")
        Long paidTo,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be more than zero")
        @Digits(integer = 10, fraction = 2, message = "Amount can have at most 2 decimal places")
        BigDecimal amount) {
}
