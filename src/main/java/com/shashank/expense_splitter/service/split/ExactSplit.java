package com.shashank.expense_splitter.service.split;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.shashank.expense_splitter.dto.ParticipantRequest;
import com.shashank.expense_splitter.entity.SplitType;
import com.shashank.expense_splitter.exception.InvalidExpenseException;

@Component
public class ExactSplit implements SplitStrategy {

    @Override
    public SplitType type() {
        return SplitType.EXACT;
    }

    @Override
    public List<BigDecimal> split(BigDecimal total, List<ParticipantRequest> participants) {
        List<BigDecimal> amounts = Splits.positiveValues(participants);
        if (Splits.sum(amounts).compareTo(total) != 0) {
            throw new InvalidExpenseException("The amounts must add up to the total");
        }
        return amounts;
    }
}
