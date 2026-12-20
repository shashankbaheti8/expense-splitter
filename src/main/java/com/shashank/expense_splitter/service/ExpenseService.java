package com.shashank.expense_splitter.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shashank.expense_splitter.dto.ExpenseRequest;
import com.shashank.expense_splitter.dto.ExpenseResponse;
import com.shashank.expense_splitter.dto.ParticipantRequest;
import com.shashank.expense_splitter.dto.SplitResponse;
import com.shashank.expense_splitter.entity.*;
import com.shashank.expense_splitter.exception.*;
import com.shashank.expense_splitter.repository.ExpenseRepository;
import com.shashank.expense_splitter.repository.GroupMemberRepository;
import com.shashank.expense_splitter.service.split.SplitStrategy;

@Service
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final GroupMemberRepository memberRepository;
    private final Map<SplitType, SplitStrategy> strategies;

    public ExpenseService(ExpenseRepository expenseRepository, GroupMemberRepository memberRepository,
                          List<SplitStrategy> strategies) {
        this.expenseRepository = expenseRepository;
        this.memberRepository = memberRepository;
        this.strategies = strategies.stream()
                .collect(Collectors.toMap(SplitStrategy::type, Function.identity()));
    }

    public ExpenseResponse add(Long userId, Long groupId, ExpenseRequest request) {
        GroupMember caller = requireMember(groupId, userId);
        requireActive(caller.getGroup());
        Expense expense = new Expense(caller.getGroup(), caller.getUser());
        apply(expense, groupId, request);
        return toResponse(expenseRepository.save(expense), caller);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> list(Long userId, Long groupId) {
        GroupMember caller = requireMember(groupId, userId);
        return expenseRepository.findByGroupIdOrderByExpenseDateDescIdDesc(groupId).stream()
                .map(e -> toResponse(e, caller))
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse get(Long userId, Long groupId, Long expenseId) {
        GroupMember caller = requireMember(groupId, userId);
        return toResponse(find(groupId, expenseId), caller);
    }

    public ExpenseResponse update(Long userId, Long groupId, Long expenseId, ExpenseRequest request) {
        GroupMember caller = requireMember(groupId, userId);
        requireActive(caller.getGroup());
        Expense expense = find(groupId, expenseId);
        requireCanEdit(expense, caller);
        apply(expense, groupId, request);
        return toResponse(expense, caller);
    }

    public void delete(Long userId, Long groupId, Long expenseId) {
        GroupMember caller = requireMember(groupId, userId);
        requireActive(caller.getGroup());
        Expense expense = find(groupId, expenseId);
        requireCanEdit(expense, caller);
        expenseRepository.delete(expense);
    }

    private void apply(Expense expense, Long groupId, ExpenseRequest request) {
        Map<Long, User> members = memberRepository.findByGroupIdOrderByIdAsc(groupId).stream()
                .map(GroupMember::getUser)
                .collect(Collectors.toMap(User::getId, Function.identity()));

        User payer = members.get(request.paidBy());
        if (payer == null) {
            throw new InvalidExpenseException("The payer must be a group member");
        }

        List<ParticipantRequest> participants = request.participants();
        var userIds = participants.stream().map(ParticipantRequest::userId).collect(Collectors.toSet());
        if (userIds.size() != participants.size()) {
            throw new InvalidExpenseException("A participant is listed twice");
        }
        if (!members.keySet().containsAll(userIds)) {
            throw new InvalidExpenseException("Every participant must be a group member");
        }

        List<BigDecimal> amounts = strategies.get(request.splitType()).split(request.amount(), participants);
        boolean keepsValue = request.splitType() == SplitType.PERCENTAGE
                || request.splitType() == SplitType.SHARES;

        expense.update(request.description(), request.amount(), payer, request.splitType(), request.expenseDate());
        expense.keepOnlySplitsFor(userIds);
        for (int i = 0; i < participants.size(); i++) {
            ParticipantRequest p = participants.get(i);
            expense.setSplit(members.get(p.userId()), amounts.get(i), keepsValue ? p.value() : null);
        }
    }

    private GroupMember requireMember(Long groupId, Long userId) {
        return memberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(GroupNotFoundException::new);
    }

    private void requireActive(Group group) {
        if (group.isArchived()) {
            throw new GroupRuleException("This group is archived");
        }
    }

    private Expense find(Long groupId, Long expenseId) {
        return expenseRepository.findByIdAndGroupId(expenseId, groupId)
                .orElseThrow(ExpenseNotFoundException::new);
    }

    private boolean canEdit(Expense expense, GroupMember caller) {
        return caller.getRole() == GroupRole.ADMIN
                || expense.getCreatedBy().getId().equals(caller.getUser().getId());
    }

    private void requireCanEdit(Expense expense, GroupMember caller) {
        if (!canEdit(expense, caller)) {
            throw new ExpenseAccessException();
        }
    }

    private ExpenseResponse toResponse(Expense e, GroupMember caller) {
        List<SplitResponse> splits = e.getSplits().stream()
                .map(s -> new SplitResponse(s.getUser().getId(), s.getUser().getName(),
                        s.getAmount(), s.getShareValue()))
                .toList();
        return new ExpenseResponse(e.getId(), e.getDescription(), e.getAmount(), e.getPaidBy().getId(),
                e.getPaidBy().getName(), e.getSplitType(), e.getExpenseDate(), canEdit(e, caller), splits);
    }
}
