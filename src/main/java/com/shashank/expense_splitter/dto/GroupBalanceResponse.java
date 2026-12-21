package com.shashank.expense_splitter.dto;

import java.math.BigDecimal;

public record GroupBalanceResponse(Long groupId, BigDecimal balance) {
}
