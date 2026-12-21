package com.shashank.expense_splitter.dto;

import java.math.BigDecimal;

public record SuggestedPaymentResponse(Long fromId, String fromName, Long toId, String toName,
                                       BigDecimal amount) {
}
