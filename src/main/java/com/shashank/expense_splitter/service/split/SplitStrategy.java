package com.shashank.expense_splitter.service.split;

import java.math.BigDecimal;
import java.util.List;

import com.shashank.expense_splitter.dto.ParticipantRequest;
import com.shashank.expense_splitter.entity.SplitType;

public interface SplitStrategy {

    SplitType type();

    List<BigDecimal> split(BigDecimal total, List<ParticipantRequest> participants);
}
