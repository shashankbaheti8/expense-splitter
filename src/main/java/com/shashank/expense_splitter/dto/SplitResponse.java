package com.shashank.expense_splitter.dto;

import java.math.BigDecimal;

public record SplitResponse(Long userId, String name, BigDecimal amount, BigDecimal shareValue) {
}
