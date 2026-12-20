package com.shashank.expense_splitter.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record ParticipantRequest(
        @NotNull(message = "Participant is required")
        Long userId,

        @Digits(integer = 10, fraction = 2, message = "Use at most 2 decimal places")
        BigDecimal value) {
}
