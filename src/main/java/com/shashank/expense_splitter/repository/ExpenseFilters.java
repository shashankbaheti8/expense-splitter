package com.shashank.expense_splitter.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.shashank.expense_splitter.entity.Expense;
import com.shashank.expense_splitter.entity.ExpenseSplit;

public final class ExpenseFilters {

    private ExpenseFilters() {
    }

    public static Specification<Expense> inGroup(Long groupId) {
        return (root, query, cb) -> cb.equal(root.get("group").get("id"), groupId);
    }

    public static Specification<Expense> descriptionContains(String text) {
        String escaped = text.trim().toLowerCase()
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return (root, query, cb) -> cb.like(cb.lower(root.get("description")), "%" + escaped + "%", '\\');
    }

    public static Specification<Expense> onOrAfter(LocalDate date) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("expenseDate"), date);
    }

    public static Specification<Expense> onOrBefore(LocalDate date) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("expenseDate"), date);
    }

    public static Specification<Expense> involves(Long userId) {
        return (root, query, cb) -> {
            var hasShare = query.subquery(Long.class);
            var split = hasShare.from(ExpenseSplit.class);
            hasShare.select(split.get("id")).where(
                    cb.equal(split.get("expense"), root),
                    cb.equal(split.get("user").get("id"), userId));
            return cb.or(cb.equal(root.get("paidBy").get("id"), userId), cb.exists(hasShare));
        };
    }
}
