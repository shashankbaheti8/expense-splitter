package com.shashank.expense_splitter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;

import com.shashank.expense_splitter.dto.*;
import com.shashank.expense_splitter.entity.SplitType;
import com.shashank.expense_splitter.exception.*;
import com.shashank.expense_splitter.service.BalanceService;
import com.shashank.expense_splitter.service.ExpenseService;
import com.shashank.expense_splitter.service.GroupService;
import com.shashank.expense_splitter.service.SettlementService;
import com.shashank.expense_splitter.service.UserService;

@SpringBootTest
@Import(TestDatabaseConfig.class)
class DatabaseIntegrationTest {

    @Autowired UserService userService;
    @Autowired GroupService groupService;
    @Autowired ExpenseService expenseService;
    @Autowired SettlementService settlementService;
    @Autowired BalanceService balanceService;

    private Long alice;
    private Long bob;
    private Long charlie;
    private Long group;

    @BeforeEach
    void createGroup() {
        String run = UUID.randomUUID().toString();
        alice = register("Alice", run);
        bob = register("Bob", run);
        charlie = register("Charlie", run);
        group = groupService.create(alice, new GroupNameRequest("Trip")).id();
        groupService.addMember(alice, group, new AddMemberRequest("bob-" + run + "@example.com"));
        groupService.addMember(alice, group, new AddMemberRequest("charlie-" + run + "@example.com"));
    }

    @Test
    void balancesAlwaysAddUpToZero() {
        add("Taxi", "100", "2026-12-01", alice, bob, charlie);

        assertMoney("66.66", balance(alice));
        assertMoney("-33.33", balance(bob));
        assertMoney("0", balance(alice).add(balance(bob)).add(balance(charlie)));
        assertMoney("66.66", balanceService.overall(alice).total());
    }

    @Test
    void payingMoreThanOwedIsAllowed() {
        add("Dinner", "100", "2026-12-01", alice, bob);

        settlementService.record(bob, group, payment(UUID.randomUUID(), "80"));

        assertMoney("30", balance(bob));
        assertMoney("-30", balance(alice));
    }

    @Test
    void onlyThePayerOrReceiverCanRecordAPayment() {
        assertThrows(SettlementAccessException.class,
                () -> settlementService.record(charlie, group, payment(UUID.randomUUID(), "10")));
    }

    @Test
    void sendingTheSamePaymentAtTheSameTimeSavesItOnce() throws Exception {
        SettlementRequest request = payment(UUID.randomUUID(), "50");

        List<Throwable> failures = runTogether(5, i -> settlementService.record(bob, group, request));

        assertEquals(List.of(), failures);
        assertEquals(1, settlementService.list(alice, group).size());
        assertThrows(GroupRuleException.class,
                () -> settlementService.record(bob, group, payment(request.requestId(), "60")));
    }

    @Test
    void memberCanLeaveOnlyAfterSettlingUp() {
        ExpenseResponse dinner = add("Dinner", "100", "2026-12-01", alice, bob);
        assertThrows(GroupRuleException.class, () -> groupService.removeMember(alice, group, bob));

        settlementService.record(bob, group, payment(UUID.randomUUID(), "50"));
        groupService.removeMember(alice, group, bob);

        assertMoney("0", balance(alice));
        assertThrows(GroupRuleException.class, () -> expenseService.delete(alice, group, dinner.id()));
    }

    @Test
    void editingAnOldVersionIsRejected() {
        ExpenseResponse dinner = add("Dinner", "100", "2026-12-01", alice, bob);
        ExpenseResponse edited = expenseService.update(alice, group, dinner.id(),
                request("Dinner", "100", "2026-12-01", dinner.version(), alice, charlie));

        assertTrue(edited.version() > dinner.version());
        assertThrows(ExpenseChangedException.class, () -> expenseService.update(alice, group, dinner.id(),
                request("Lunch", "200", "2026-12-01", dinner.version(), alice, bob)));

        ExpenseResponse saved = expenseService.get(alice, group, dinner.id());
        assertEquals("Dinner", saved.description());
        assertEquals(edited.version(), saved.version());
        assertEquals(edited.splits(), saved.splits());
    }

    @Test
    void onlyOneOfSeveralEditsAtTheSameTimeIsSaved() throws Exception {
        ExpenseResponse dinner = add("Dinner", "100", "2026-12-01", alice, bob);

        List<Throwable> failures = runTogether(5, i -> expenseService.update(alice, group, dinner.id(),
                request("Edit " + i, "100", "2026-12-01", dinner.version(), alice, bob, charlie)));

        assertEquals(4, failures.size());
        assertTrue(failures.stream().allMatch(e -> e instanceof ExpenseChangedException
                || e instanceof OptimisticLockingFailureException), failures::toString);
        assertEquals(3, expenseService.get(alice, group, dinner.id()).splits().size());
    }

    @Test
    void expensesCanBeSearchedAndFiltered() {
        add("Taxi to airport", "100", "2026-12-01", alice, bob);
        add("100% juice", "200", "2026-12-10", alice, charlie);
        add("Dinner", "300", "2026-12-20", alice, bob, charlie);

        assertEquals(List.of("Taxi to airport"), search("TAXI", null, null, null, 0));
        assertEquals(List.of("100% juice"), search("%", null, null, null, 0));
        assertEquals(List.of("Dinner", "100% juice"), search(null, "2026-12-10", "2026-12-20", null, 0));
        assertEquals(List.of("Dinner", "Taxi to airport"), search(null, null, null, bob, 0));
        assertEquals(List.of("Taxi to airport"), search("a", null, "2026-12-09", bob, 0));
        assertThrows(InvalidExpenseException.class, () -> search(null, "2026-12-20", "2026-12-10", null, 0));
    }

    @Test
    void expensesAreReturnedTenPerPage() {
        IntStream.rangeClosed(1, 12).forEach(i -> add("Expense " + i, "10", "2026-12-01", alice, bob));

        ExpensePageResponse first = expenseService.search(alice, group, null, null, null, null, 0);

        assertEquals(10, first.items().size());
        assertEquals(2, first.totalPages());
        assertEquals(12, first.totalItems());
        assertEquals(List.of("Expense 2", "Expense 1"), search(null, null, null, null, 1));
    }

    private interface Action {
        Object run(int number);
    }

    private List<Throwable> runTogether(int count, Action action) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Throwable> failures = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(count)) {
            List<Future<Object>> results = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                int number = i;
                Callable<Object> task = () -> {
                    start.await();
                    return action.run(number);
                };
                results.add(pool.submit(task));
            }
            start.countDown();
            for (Future<Object> result : results) {
                try {
                    result.get();
                } catch (ExecutionException e) {
                    failures.add(e.getCause());
                }
            }
        }
        return failures;
    }

    private Long register(String name, String run) {
        return userService.register(new RegisterRequest(name, name.toLowerCase() + "-" + run + "@example.com",
                "secret123")).id();
    }

    private ExpenseRequest request(String description, String amount, String date, Long version, Long... people) {
        List<ParticipantRequest> participants = List.of(people).stream()
                .map(id -> new ParticipantRequest(id, null))
                .toList();
        return new ExpenseRequest(description, new BigDecimal(amount), alice, SplitType.EQUAL,
                LocalDate.parse(date), participants, version);
    }

    private ExpenseResponse add(String description, String amount, String date, Long... people) {
        ExpenseResponse saved = expenseService.add(alice, group, request(description, amount, date, null, people));
        return expenseService.get(alice, group, saved.id());
    }

    private SettlementRequest payment(UUID requestId, String amount) {
        return new SettlementRequest(requestId, bob, alice, new BigDecimal(amount));
    }

    private List<String> search(String text, String from, String to, Long memberId, int page) {
        return expenseService.search(alice, group, text, from == null ? null : LocalDate.parse(from),
                        to == null ? null : LocalDate.parse(to), memberId, page)
                .items().stream().map(ExpenseResponse::description).toList();
    }

    private BigDecimal balance(Long userId) {
        return balanceService.balanceOf(group, userId);
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "expected " + expected + " but was " + actual);
    }
}
