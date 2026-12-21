package com.shashank.expense_splitter.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.shashank.expense_splitter.dto.GroupNameRequest;
import com.shashank.expense_splitter.entity.Group;
import com.shashank.expense_splitter.entity.GroupMember;
import com.shashank.expense_splitter.entity.GroupRole;
import com.shashank.expense_splitter.entity.User;
import com.shashank.expense_splitter.exception.GroupNotFoundException;
import com.shashank.expense_splitter.exception.GroupRuleException;
import com.shashank.expense_splitter.exception.NotGroupAdminException;
import com.shashank.expense_splitter.repository.GroupMemberRepository;
import com.shashank.expense_splitter.repository.GroupRepository;
import com.shashank.expense_splitter.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class GroupServiceTest {

    @Mock GroupRepository groupRepository;
    @Mock GroupMemberRepository memberRepository;
    @Mock UserRepository userRepository;
    @Mock BalanceService balanceService;
    @InjectMocks GroupService groupService;

    private Group group;
    private GroupMember admin;
    private GroupMember member;

    @BeforeEach
    void setUp() {
        User owner = new User("Owner", "owner@example.com", "hash");
        User friend = new User("Friend", "friend@example.com", "hash");
        ReflectionTestUtils.setField(owner, "id", 1L);
        ReflectionTestUtils.setField(friend, "id", 2L);
        group = new Group("Goa Trip", owner);
        admin = new GroupMember(group, owner, GroupRole.ADMIN);
        member = new GroupMember(group, friend, GroupRole.MEMBER);
    }

    @Test
    void nonMemberCannotSeeTheGroup() {
        when(memberRepository.findByGroupIdAndUserId(10L, 3L)).thenReturn(Optional.empty());

        assertThrows(GroupNotFoundException.class, () -> groupService.get(3L, 10L));
    }

    @Test
    void memberCannotRename() {
        when(memberRepository.findByGroupIdAndUserId(10L, 2L)).thenReturn(Optional.of(member));

        assertThrows(NotGroupAdminException.class,
                () -> groupService.rename(2L, 10L, new GroupNameRequest("New name")));
    }

    @Test
    void memberCanLeave() {
        when(memberRepository.findByGroupIdAndUserId(10L, 2L)).thenReturn(Optional.of(member));

        when(balanceService.balanceOf(10L, 2L)).thenReturn(new BigDecimal("0.00"));

        groupService.removeMember(2L, 10L, 2L);

        verify(memberRepository).delete(member);
    }

    @Test
    void memberWhoOwesMoneyCannotLeave() {
        when(memberRepository.findByGroupIdAndUserId(10L, 2L)).thenReturn(Optional.of(member));
        when(balanceService.balanceOf(10L, 2L)).thenReturn(new BigDecimal("-50.00"));

        assertThrows(GroupRuleException.class, () -> groupService.removeMember(2L, 10L, 2L));
        verify(memberRepository, never()).delete(any());
    }

    @Test
    void lastAdminCannotLeave() {
        when(memberRepository.findByGroupIdAndUserId(10L, 1L)).thenReturn(Optional.of(admin));
        when(memberRepository.countByGroupIdAndRole(10L, GroupRole.ADMIN)).thenReturn(1L);

        assertThrows(GroupRuleException.class, () -> groupService.removeMember(1L, 10L, 1L));
        verify(memberRepository, never()).delete(any());
    }

    @Test
    void archivedGroupCannotBeRenamed() {
        group.archive();
        when(memberRepository.findByGroupIdAndUserId(10L, 1L)).thenReturn(Optional.of(admin));

        assertThrows(GroupRuleException.class,
                () -> groupService.rename(1L, 10L, new GroupNameRequest("New name")));
    }
}
