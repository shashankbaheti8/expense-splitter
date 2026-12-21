package com.shashank.expense_splitter.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shashank.expense_splitter.dto.BalanceResponse;
import com.shashank.expense_splitter.dto.GroupBalanceResponse;
import com.shashank.expense_splitter.dto.OverallBalanceResponse;
import com.shashank.expense_splitter.dto.SuggestedPaymentResponse;
import com.shashank.expense_splitter.entity.User;
import com.shashank.expense_splitter.exception.GroupNotFoundException;
import com.shashank.expense_splitter.repository.ExpenseRepository;
import com.shashank.expense_splitter.repository.GroupMemberRepository;
import com.shashank.expense_splitter.repository.GroupTotal;
import com.shashank.expense_splitter.repository.SettlementRepository;
import com.shashank.expense_splitter.repository.UserTotal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BalanceService {

    private final ExpenseRepository expenseRepository;
    private final SettlementRepository settlementRepository;
    private final GroupMemberRepository memberRepository;

    public List<BalanceResponse> forGroup(Long userId, Long groupId) {
        requireMember(groupId, userId);
        return calculate(groupId);
    }

    public List<SuggestedPaymentResponse> suggestedPayments(Long userId, Long groupId) {
        requireMember(groupId, userId);
        return DebtSimplifier.simplify(calculate(groupId));
    }

    public BigDecimal balanceOf(Long groupId, Long userId) {
        return calculate(groupId).stream()
                .filter(b -> b.userId().equals(userId))
                .map(BalanceResponse::balance)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }

    public OverallBalanceResponse overall(Long userId) {
        Map<Long, BigDecimal> paid = byGroup(expenseRepository.paidByUser(userId));
        Map<Long, BigDecimal> share = byGroup(expenseRepository.shareOfUser(userId));
        Map<Long, BigDecimal> sent = byGroup(settlementRepository.sentByUser(userId));
        Map<Long, BigDecimal> received = byGroup(settlementRepository.receivedByUser(userId));

        List<GroupBalanceResponse> groups = memberRepository
                .findByUserIdAndGroupArchivedFalseOrderByIdAsc(userId).stream()
                .map(m -> m.getGroup().getId())
                .map(id -> new GroupBalanceResponse(id,
                        balance(valueOf(paid, id), valueOf(share, id), valueOf(sent, id), valueOf(received, id))))
                .toList();
        BigDecimal total = groups.stream()
                .map(GroupBalanceResponse::balance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new OverallBalanceResponse(total, groups);
    }

    private List<BalanceResponse> calculate(Long groupId) {
        Map<Long, BigDecimal> paid = byUser(expenseRepository.totalPaid(groupId));
        Map<Long, BigDecimal> share = byUser(expenseRepository.totalShare(groupId));
        Map<Long, BigDecimal> sent = byUser(settlementRepository.totalSent(groupId));
        Map<Long, BigDecimal> received = byUser(settlementRepository.totalReceived(groupId));

        return memberRepository.findByGroupIdOrderByIdAsc(groupId).stream()
                .map(member -> {
                    User user = member.getUser();
                    BigDecimal p = valueOf(paid, user.getId());
                    BigDecimal s = valueOf(share, user.getId());
                    BigDecimal out = valueOf(sent, user.getId());
                    BigDecimal in = valueOf(received, user.getId());
                    return new BalanceResponse(user.getId(), user.getName(), p, s, out, in, balance(p, s, out, in));
                })
                .toList();
    }

    private BigDecimal balance(BigDecimal paid, BigDecimal share, BigDecimal sent, BigDecimal received) {
        return paid.subtract(share).add(sent).subtract(received);
    }

    private BigDecimal valueOf(Map<Long, BigDecimal> totals, Long id) {
        return totals.getOrDefault(id, BigDecimal.ZERO);
    }

    private Map<Long, BigDecimal> byUser(List<UserTotal> totals) {
        return totals.stream().collect(Collectors.toMap(UserTotal::getUserId, UserTotal::getTotal));
    }

    private Map<Long, BigDecimal> byGroup(List<GroupTotal> totals) {
        return totals.stream().collect(Collectors.toMap(GroupTotal::getGroupId, GroupTotal::getTotal));
    }

    private void requireMember(Long groupId, Long userId) {
        if (!memberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new GroupNotFoundException();
        }
    }
}
