package com.shashank.expense_splitter.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.shashank.expense_splitter.entity.SplitType;

public record ExpenseResponse(Long id, String description, BigDecimal amount, Long paidById,
                              String paidByName, SplitType splitType, LocalDate expenseDate,
                              boolean canEdit, Long version, List<SplitResponse> splits) {
}
