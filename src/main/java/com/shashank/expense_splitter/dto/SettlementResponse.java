package com.shashank.expense_splitter.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record SettlementResponse(Long id, Long paidById, String paidByName, Long paidToId, String paidToName,
                                 BigDecimal amount, Instant createdAt, boolean canDelete) {
}
