package com.shashank.expense_splitter.service.split;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.shashank.expense_splitter.dto.ParticipantRequest;
import com.shashank.expense_splitter.entity.SplitType;

@Component
public class SharesSplit implements SplitStrategy {

    @Override
    public SplitType type() {
        return SplitType.SHARES;
    }

    @Override
    public List<BigDecimal> split(BigDecimal total, List<ParticipantRequest> participants) {
        return Splits.proportional(total, Splits.positiveValues(participants));
    }
}
