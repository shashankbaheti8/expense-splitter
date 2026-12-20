package com.shashank.expense_splitter.service.split;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.shashank.expense_splitter.dto.ParticipantRequest;
import com.shashank.expense_splitter.exception.InvalidExpenseException;

class SplitStrategyTest {

    private static List<ParticipantRequest> people(String... values) {
        return Arrays.stream(values)
                .map(v -> new ParticipantRequest(1L, v == null ? null : new BigDecimal(v)))
                .toList();
    }

    private static List<BigDecimal> money(String... values) {
        return Arrays.stream(values).map(BigDecimal::new).toList();
    }

    @Test
    void equalSplitGivesTheLeftoverPaisaToTheFirstPerson() {
        assertEquals(money("33.34", "33.33", "33.33"),
                new EqualSplit().split(new BigDecimal("100.00"), people(null, null, null)));
    }

    @Test
    void sharesAreProportional() {
        assertEquals(money("600.00", "300.00"),
                new SharesSplit().split(new BigDecimal("900"), people("2", "1")));
    }

    @Test
    void percentageLeftoverGoesToTheLargestRemainder() {
        assertEquals(money("0.00", "0.01"),
                new PercentageSplit().split(new BigDecimal("0.01"), people("30", "70")));
    }

    @Test
    void percentagesMustAddUpToHundred() {
        assertThrows(InvalidExpenseException.class,
                () -> new PercentageSplit().split(new BigDecimal("100"), people("50", "40")));
    }

    @Test
    void exactAmountsMustAddUpToTheTotal() {
        assertThrows(InvalidExpenseException.class,
                () -> new ExactSplit().split(new BigDecimal("100"), people("60", "30")));
    }
}
