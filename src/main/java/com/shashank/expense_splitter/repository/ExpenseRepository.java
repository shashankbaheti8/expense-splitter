package com.shashank.expense_splitter.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shashank.expense_splitter.entity.Expense;

public interface ExpenseRepository extends JpaRepository<Expense, Long>, JpaSpecificationExecutor<Expense> {

    @Override
    @EntityGraph(attributePaths = {"paidBy", "createdBy"})
    Page<Expense> findAll(Specification<Expense> filter, Pageable pageable);

    @EntityGraph(attributePaths = {"paidBy", "createdBy", "splits", "splits.user"})
    Optional<Expense> findByIdAndGroupId(Long id, Long groupId);

    @Query("""
            select e.paidBy.id as userId, sum(e.amount) as total
            from Expense e
            where e.group.id = :groupId
            group by e.paidBy.id""")
    List<UserTotal> totalPaid(@Param("groupId") Long groupId);

    @Query("""
            select s.user.id as userId, sum(s.amount) as total
            from Expense e join e.splits s
            where e.group.id = :groupId
            group by s.user.id""")
    List<UserTotal> totalShare(@Param("groupId") Long groupId);

    @Query("""
            select e.group.id as groupId, sum(e.amount) as total
            from Expense e
            where e.paidBy.id = :userId
            group by e.group.id""")
    List<GroupTotal> paidByUser(@Param("userId") Long userId);

    @Query("""
            select e.group.id as groupId, sum(s.amount) as total
            from Expense e join e.splits s
            where s.user.id = :userId
            group by e.group.id""")
    List<GroupTotal> shareOfUser(@Param("userId") Long userId);
}
