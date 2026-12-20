package com.shashank.expense_splitter.service.split;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import com.shashank.expense_splitter.dto.ParticipantRequest;
import com.shashank.expense_splitter.exception.InvalidExpenseException;

final class Splits {

    private Splits() {
    }

    static List<BigDecimal> proportional(BigDecimal total, List<BigDecimal> weights) {
        BigInteger paise = total.movePointRight(2).toBigIntegerExact();
        List<BigInteger> units = weights.stream().map(w -> w.movePointRight(2).toBigIntegerExact()).toList();
        BigInteger sum = units.stream().reduce(BigInteger.ZERO, BigInteger::add);

        List<BigInteger> shares = new ArrayList<>();
        List<BigInteger> remainders = new ArrayList<>();
        for (BigInteger weight : units) {
            BigInteger[] result = paise.multiply(weight).divideAndRemainder(sum);
            shares.add(result[0]);
            remainders.add(result[1]);
        }

        int leftover = paise.subtract(shares.stream().reduce(BigInteger.ZERO, BigInteger::add)).intValueExact();
        IntStream.range(0, shares.size()).boxed()
                .sorted(Comparator.comparing((Integer i) -> remainders.get(i)).reversed())
                .limit(leftover)
                .forEach(i -> shares.set(i, shares.get(i).add(BigInteger.ONE)));

        return shares.stream().map(s -> new BigDecimal(s, 2)).toList();
    }

    static List<BigDecimal> positiveValues(List<ParticipantRequest> participants) {
        return participants.stream().map(p -> {
            if (p.value() == null || p.value().signum() <= 0) {
                throw new InvalidExpenseException("Enter a value above zero for every participant");
            }
            return p.value();
        }).toList();
    }

    static BigDecimal sum(List<BigDecimal> values) {
        return values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
