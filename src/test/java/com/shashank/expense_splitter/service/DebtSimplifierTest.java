package com.shashank.expense_splitter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.shashank.expense_splitter.dto.BalanceResponse;

class DebtSimplifierTest {

    private static BalanceResponse person(long id, String name, String balance) {
        BigDecimal zero = BigDecimal.ZERO;
        return new BalanceResponse(id, name, zero, zero, zero, zero, new BigDecimal(balance));
    }

    private static List<String> paymentsFor(BalanceResponse... balances) {
        return DebtSimplifier.simplify(List.of(balances)).stream()
                .map(p -> p.fromName() + " pays " + p.toName() + " " + p.amount())
                .toList();
    }

    @Test
    void everyonePaysTheOnlyCreditor() {
        assertEquals(List.of("Bob pays Alice 1483.33", "David pays Alice 1350.00", "Charlie pays Alice 233.33"),
                paymentsFor(person(1, "Alice", "3066.66"), person(2, "Bob", "-1483.33"),
                        person(3, "Charlie", "-233.33"), person(4, "David", "-1350.00")));
    }

    @Test
    void oneDebtorPaysTwoCreditors() {
        assertEquals(List.of("Charlie pays Alice 60.00", "Charlie pays Bob 40.00"),
                paymentsFor(person(1, "Alice", "60.00"), person(2, "Bob", "40.00"),
                        person(3, "Charlie", "-100.00")));
    }

    @Test
    void settledGroupNeedsNoPayments() {
        assertTrue(paymentsFor(person(1, "Alice", "0.00"), person(2, "Bob", "0")).isEmpty());
    }
}
