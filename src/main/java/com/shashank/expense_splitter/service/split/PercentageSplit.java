package com.shashank.expense_splitter.service.split;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.shashank.expense_splitter.dto.ParticipantRequest;
import com.shashank.expense_splitter.entity.SplitType;
import com.shashank.expense_splitter.exception.InvalidExpenseException;

@Component
public class PercentageSplit implements SplitStrategy {

    @Override
    public SplitType type() {
        return SplitType.PERCENTAGE;
    }

    @Override
    public List<BigDecimal> split(BigDecimal total, List<ParticipantRequest> participants) {
        List<BigDecimal> percentages = Splits.positiveValues(participants);
        if (Splits.sum(percentages).compareTo(BigDecimal.valueOf(100)) != 0) {
            throw new InvalidExpenseException("The percentages must add up to 100");
        }
        return Splits.proportional(total, percentages);
    }
}
