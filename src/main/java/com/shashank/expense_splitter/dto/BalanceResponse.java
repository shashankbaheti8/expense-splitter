package com.shashank.expense_splitter.dto;

import java.math.BigDecimal;

public record BalanceResponse(Long userId, String name, BigDecimal paid, BigDecimal share,
                              BigDecimal sent, BigDecimal received, BigDecimal balance) {
}
