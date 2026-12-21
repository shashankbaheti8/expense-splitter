package com.shashank.expense_splitter.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.shashank.expense_splitter.entity.SplitType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record ExpenseRequest(
        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Description is too long")
        String description,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be more than zero")
        @Digits(integer = 10, fraction = 2, message = "Amount can have at most 2 decimal places")
        BigDecimal amount,

        @NotNull(message = "Payer is required")
        Long paidBy,

        @NotNull(message = "Split type is required")
        SplitType splitType,

        @NotNull(message = "Date is required")
        LocalDate expenseDate,

        @NotEmpty(message = "Choose at least one participant")
        List<@NotNull @Valid ParticipantRequest> participants,

        Long version) {
}
