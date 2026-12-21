package com.shashank.expense_splitter.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import com.shashank.expense_splitter.dto.BalanceResponse;
import com.shashank.expense_splitter.dto.SuggestedPaymentResponse;

final class DebtSimplifier {

    private record Remaining(BalanceResponse person, BigDecimal amount) {
    }

    private static final Comparator<Remaining> LARGEST_FIRST = Comparator
            .comparing(Remaining::amount).reversed()
            .thenComparing(r -> r.person().userId());

    private DebtSimplifier() {
    }

    static List<SuggestedPaymentResponse> simplify(List<BalanceResponse> balances) {
        PriorityQueue<Remaining> debtors = new PriorityQueue<>(LARGEST_FIRST);
        PriorityQueue<Remaining> creditors = new PriorityQueue<>(LARGEST_FIRST);
        for (BalanceResponse person : balances) {
            if (person.balance().signum() < 0) {
                debtors.add(new Remaining(person, person.balance().negate()));
            } else if (person.balance().signum() > 0) {
                creditors.add(new Remaining(person, person.balance()));
            }
        }

        List<SuggestedPaymentResponse> payments = new ArrayList<>();
        while (!debtors.isEmpty() && !creditors.isEmpty()) {
            Remaining debtor = debtors.poll();
            Remaining creditor = creditors.poll();
            BigDecimal amount = debtor.amount().min(creditor.amount());
            payments.add(new SuggestedPaymentResponse(debtor.person().userId(), debtor.person().name(),
                    creditor.person().userId(), creditor.person().name(), amount));
            addBack(debtors, debtor, amount);
            addBack(creditors, creditor, amount);
        }
        return payments;
    }

    private static void addBack(PriorityQueue<Remaining> queue, Remaining entry, BigDecimal settled) {
        BigDecimal left = entry.amount().subtract(settled);
        if (left.signum() > 0) {
            queue.add(new Remaining(entry.person(), left));
        }
    }
}
