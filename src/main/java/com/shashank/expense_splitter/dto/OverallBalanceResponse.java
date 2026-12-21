package com.shashank.expense_splitter.dto;

import java.math.BigDecimal;
import java.util.List;

public record OverallBalanceResponse(BigDecimal total, List<GroupBalanceResponse> groups) {
}
