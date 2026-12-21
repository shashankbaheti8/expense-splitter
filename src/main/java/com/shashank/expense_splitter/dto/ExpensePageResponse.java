package com.shashank.expense_splitter.dto;

import java.util.List;

public record ExpensePageResponse(List<ExpenseResponse> items, int page, int totalPages, long totalItems) {
}
