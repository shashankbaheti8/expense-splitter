package com.shashank.expense_splitter.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shashank.expense_splitter.dto.AddMemberRequest;
import com.shashank.expense_splitter.dto.GroupNameRequest;
import com.shashank.expense_splitter.dto.GroupResponse;
import com.shashank.expense_splitter.dto.GroupSummaryResponse;
import com.shashank.expense_splitter.dto.MemberResponse;
import com.shashank.expense_splitter.entity.Group;
import com.shashank.expense_splitter.entity.GroupMember;
import com.shashank.expense_splitter.entity.GroupRole;
import com.shashank.expense_splitter.entity.User;
import com.shashank.expense_splitter.exception.GroupNotFoundException;
import com.shashank.expense_splitter.exception.GroupRuleException;
import com.shashank.expense_splitter.exception.NotGroupAdminException;
import com.shashank.expense_splitter.exception.UserNotFoundException;
import com.shashank.expense_splitter.repository.GroupMemberRepository;
import com.shashank.expense_splitter.repository.GroupRepository;
import com.shashank.expense_splitter.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final BalanceService balanceService;

    public GroupResponse create(Long userId, GroupNameRequest request) {
        User creator = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
        Group group = groupRepository.save(new Group(request.name(), creator));
        memberRepository.save(new GroupMember(group, creator, GroupRole.ADMIN));
        return toResponse(group);
    }

    @Transactional(readOnly = true)
    public List<GroupSummaryResponse> listMine(Long userId) {
        return memberRepository.findByUserIdAndGroupArchivedFalseOrderByIdAsc(userId).stream()
                .map(m -> new GroupSummaryResponse(m.getGroup().getId(), m.getGroup().getName(), m.getRole()))
                .toList();
    }

    @Transactional(readOnly = true)
    public GroupResponse get(Long userId, Long groupId) {
        return toResponse(requireMember(groupId, userId).getGroup());
    }

    public GroupResponse rename(Long userId, Long groupId, GroupNameRequest request) {
        Group group = requireActiveAdmin(groupId, userId);
        group.rename(request.name());
        return toResponse(group);
    }

    public void archive(Long userId, Long groupId) {
        requireActiveAdmin(groupId, userId).archive();
    }

    public GroupResponse addMember(Long userId, Long groupId, AddMemberRequest request) {
        Group group = requireActiveAdmin(groupId, userId);
        User user = userRepository.findByEmail(request.email()).orElseThrow(UserNotFoundException::new);
        if (memberRepository.existsByGroupIdAndUserId(groupId, user.getId())) {
            throw new GroupRuleException("User is already a member");
        }
        memberRepository.save(new GroupMember(group, user, GroupRole.MEMBER));
        return toResponse(group);
    }

    // An admin can remove anyone; a member can only remove themselves (leave).
    public void removeMember(Long userId, Long groupId, Long memberUserId) {
        GroupMember caller = requireMember(groupId, userId);
        if (!userId.equals(memberUserId) && caller.getRole() != GroupRole.ADMIN) {
            throw new NotGroupAdminException();
        }
        requireActive(caller.getGroup());
        GroupMember target = memberRepository.findByGroupIdAndUserId(groupId, memberUserId)
                .orElseThrow(UserNotFoundException::new);
        if (target.getRole() == GroupRole.ADMIN
                && memberRepository.countByGroupIdAndRole(groupId, GroupRole.ADMIN) == 1) {
            throw new GroupRuleException("A group needs at least one admin");
        }
        if (balanceService.balanceOf(groupId, memberUserId).signum() != 0) {
            throw new GroupRuleException("Settle up first: this member's balance must be 0 before leaving the group");
        }
        memberRepository.delete(target);
    }

    // A non-member gets "not found", so group IDs reveal nothing.
    private GroupMember requireMember(Long groupId, Long userId) {
        return memberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(GroupNotFoundException::new);
    }

    private Group requireActiveAdmin(Long groupId, Long userId) {
        GroupMember member = requireMember(groupId, userId);
        if (member.getRole() != GroupRole.ADMIN) {
            throw new NotGroupAdminException();
        }
        requireActive(member.getGroup());
        return member.getGroup();
    }

    private void requireActive(Group group) {
        if (group.isArchived()) {
            throw new GroupRuleException("This group is archived");
        }
    }

    private GroupResponse toResponse(Group group) {
        List<MemberResponse> members = memberRepository.findByGroupIdOrderByIdAsc(group.getId()).stream()
                .map(m -> new MemberResponse(m.getUser().getId(), m.getUser().getName(),
                        m.getUser().getEmail(), m.getRole()))
                .toList();
        return new GroupResponse(group.getId(), group.getName(), group.isArchived(), members);
    }
}
