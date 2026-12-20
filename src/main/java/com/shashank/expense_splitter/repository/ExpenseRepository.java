package com.shashank.expense_splitter.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.shashank.expense_splitter.entity.Expense;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @EntityGraph(attributePaths = {"paidBy", "createdBy", "splits", "splits.user"})
    List<Expense> findByGroupIdOrderByExpenseDateDescIdDesc(Long groupId);

    @EntityGraph(attributePaths = {"paidBy", "createdBy", "splits", "splits.user"})
    Optional<Expense> findByIdAndGroupId(Long id, Long groupId);
}
