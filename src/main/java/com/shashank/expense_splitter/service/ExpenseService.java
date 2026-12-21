package com.shashank.expense_splitter.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shashank.expense_splitter.dto.ExpensePageResponse;
import com.shashank.expense_splitter.dto.ExpenseRequest;
import com.shashank.expense_splitter.dto.ExpenseResponse;
import com.shashank.expense_splitter.dto.ParticipantRequest;
import com.shashank.expense_splitter.dto.SplitResponse;
import com.shashank.expense_splitter.entity.*;
import com.shashank.expense_splitter.exception.*;
import com.shashank.expense_splitter.repository.ExpenseFilters;
import com.shashank.expense_splitter.repository.ExpenseRepository;
import com.shashank.expense_splitter.repository.GroupMemberRepository;
import com.shashank.expense_splitter.service.split.SplitStrategy;

@Service
@Transactional
public class ExpenseService {

    private static final int PAGE_SIZE = 10;
    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "expenseDate", "id");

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
        return toResponse(expenseRepository.save(expense), caller, memberIds(groupId));
    }

    @Transactional(readOnly = true)
    public ExpensePageResponse search(Long userId, Long groupId, String text, LocalDate from, LocalDate to,
                                      Long memberId, int page) {
        GroupMember caller = requireMember(groupId, userId);
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidExpenseException("The start date can't be after the end date");
        }

        Specification<Expense> filter = ExpenseFilters.inGroup(groupId);
        if (text != null && !text.isBlank()) {
            filter = filter.and(ExpenseFilters.descriptionContains(text));
        }
        if (from != null) {
            filter = filter.and(ExpenseFilters.onOrAfter(from));
        }
        if (to != null) {
            filter = filter.and(ExpenseFilters.onOrBefore(to));
        }
        if (memberId != null) {
            filter = filter.and(ExpenseFilters.involves(memberId));
        }

        Page<Expense> result = expenseRepository.findAll(filter,
                PageRequest.of(Math.max(page, 0), PAGE_SIZE, NEWEST_FIRST));
        Set<Long> memberIds = memberIds(groupId);
        List<ExpenseResponse> items = result.getContent().stream()
                .map(e -> toResponse(e, caller, memberIds))
                .toList();
        return new ExpensePageResponse(items, result.getNumber(), result.getTotalPages(), result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public ExpenseResponse get(Long userId, Long groupId, Long expenseId) {
        GroupMember caller = requireMember(groupId, userId);
        return toResponse(find(groupId, expenseId), caller, memberIds(groupId));
    }

    public ExpenseResponse update(Long userId, Long groupId, Long expenseId, ExpenseRequest request) {
        GroupMember caller = requireMember(groupId, userId);
        requireActive(caller.getGroup());
        Expense expense = find(groupId, expenseId);
        requireCanEdit(expense, caller, groupId);
        if (request.version() == null) {
            throw new InvalidExpenseException("Version is required when editing an expense");
        }
        if (!request.version().equals(expense.getVersion())) {
            throw new ExpenseChangedException();
        }
        apply(expense, groupId, request);
        return toResponse(expense, caller, memberIds(groupId));
    }

    public void delete(Long userId, Long groupId, Long expenseId) {
        GroupMember caller = requireMember(groupId, userId);
        requireActive(caller.getGroup());
        Expense expense = find(groupId, expenseId);
        requireCanEdit(expense, caller, groupId);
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
        expenseRepository.flush();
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

    private Set<Long> memberIds(Long groupId) {
        return memberRepository.findByGroupIdOrderByIdAsc(groupId).stream()
                .map(m -> m.getUser().getId())
                .collect(Collectors.toSet());
    }

    private boolean hasPermission(Expense expense, GroupMember caller) {
        return caller.getRole() == GroupRole.ADMIN
                || expense.getCreatedBy().getId().equals(caller.getUser().getId());
    }

    private void requireCanEdit(Expense expense, GroupMember caller, Long groupId) {
        if (!hasPermission(expense, caller)) {
            throw new ExpenseAccessException();
        }
        if (!expense.involvesOnly(memberIds(groupId))) {
            throw new GroupRuleException("This expense includes someone who has left the group");
        }
    }

    private ExpenseResponse toResponse(Expense e, GroupMember caller, Set<Long> memberIds) {
        List<SplitResponse> splits = e.getSplits().stream()
                .map(s -> new SplitResponse(s.getUser().getId(), s.getUser().getName(),
                        s.getAmount(), s.getShareValue()))
                .toList();
        return new ExpenseResponse(e.getId(), e.getDescription(), e.getAmount(), e.getPaidBy().getId(),
                e.getPaidBy().getName(), e.getSplitType(), e.getExpenseDate(),
                hasPermission(e, caller) && e.involvesOnly(memberIds), e.getVersion(), splits);
    }
}
