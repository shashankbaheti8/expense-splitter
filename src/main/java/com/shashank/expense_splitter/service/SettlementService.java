package com.shashank.expense_splitter.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shashank.expense_splitter.dto.SettlementRequest;
import com.shashank.expense_splitter.dto.SettlementResponse;
import com.shashank.expense_splitter.entity.Group;
import com.shashank.expense_splitter.entity.GroupMember;
import com.shashank.expense_splitter.entity.Settlement;
import com.shashank.expense_splitter.entity.User;
import com.shashank.expense_splitter.exception.GroupNotFoundException;
import com.shashank.expense_splitter.exception.GroupRuleException;
import com.shashank.expense_splitter.exception.InvalidSettlementException;
import com.shashank.expense_splitter.exception.SettlementAccessException;
import com.shashank.expense_splitter.exception.SettlementNotFoundException;
import com.shashank.expense_splitter.repository.GroupMemberRepository;
import com.shashank.expense_splitter.repository.GroupRepository;
import com.shashank.expense_splitter.repository.SettlementRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final GroupRepository groupRepository;
    private final GroupMemberRepository memberRepository;

    public SettlementResponse record(Long userId, Long groupId, SettlementRequest request) {
        Map<Long, User> members = requireMember(groupId, userId);
        if (!userId.equals(request.paidBy()) && !userId.equals(request.paidTo())) {
            throw new SettlementAccessException();
        }
        if (request.paidBy().equals(request.paidTo())) {
            throw new InvalidSettlementException("The payer and the receiver must be different people");
        }
        if (!members.containsKey(request.paidBy()) || !members.containsKey(request.paidTo())) {
            throw new InvalidSettlementException("Both people must be group members");
        }

        Group group = groupRepository.findWithLockById(groupId).orElseThrow(GroupNotFoundException::new);
        Optional<Settlement> existing =
                settlementRepository.findByGroupIdAndRequestId(groupId, request.requestId());
        if (existing.isPresent()) {
            if (!existing.get().hasSameDetails(request.paidBy(), request.paidTo(), request.amount())) {
                throw new GroupRuleException("This request was already used for a different payment");
            }
            return toResponse(existing.get(), userId, members);
        }

        requireActive(group);
        Settlement settlement = new Settlement(group, members.get(request.paidBy()),
                members.get(request.paidTo()), request.amount(), request.requestId());
        return toResponse(settlementRepository.save(settlement), userId, members);
    }

    @Transactional(readOnly = true)
    public List<SettlementResponse> list(Long userId, Long groupId) {
        Map<Long, User> members = requireMember(groupId, userId);
        return settlementRepository.findByGroupIdOrderByIdDesc(groupId).stream()
                .map(s -> toResponse(s, userId, members))
                .toList();
    }

    public void delete(Long userId, Long groupId, Long settlementId) {
        Map<Long, User> members = requireMember(groupId, userId);
        Settlement settlement = settlementRepository.findByIdAndGroupId(settlementId, groupId)
                .orElseThrow(SettlementNotFoundException::new);
        if (!settlement.involves(userId)) {
            throw new SettlementAccessException();
        }
        requireActive(settlement.getGroup());
        if (!bothAreMembers(settlement, members)) {
            throw new GroupRuleException("This payment includes someone who has left the group");
        }
        settlementRepository.delete(settlement);
    }

    private Map<Long, User> requireMember(Long groupId, Long userId) {
        Map<Long, User> members = memberRepository.findByGroupIdOrderByIdAsc(groupId).stream()
                .map(GroupMember::getUser)
                .collect(Collectors.toMap(User::getId, Function.identity()));
        if (!members.containsKey(userId)) {
            throw new GroupNotFoundException();
        }
        return members;
    }

    private void requireActive(Group group) {
        if (group.isArchived()) {
            throw new GroupRuleException("This group is archived");
        }
    }

    private boolean bothAreMembers(Settlement s, Map<Long, User> members) {
        return members.containsKey(s.getPaidBy().getId()) && members.containsKey(s.getPaidTo().getId());
    }

    private SettlementResponse toResponse(Settlement s, Long userId, Map<Long, User> members) {
        return new SettlementResponse(s.getId(), s.getPaidBy().getId(), s.getPaidBy().getName(),
                s.getPaidTo().getId(), s.getPaidTo().getName(), s.getAmount(), s.getCreatedAt(),
                s.involves(userId) && bothAreMembers(s, members));
    }
}
