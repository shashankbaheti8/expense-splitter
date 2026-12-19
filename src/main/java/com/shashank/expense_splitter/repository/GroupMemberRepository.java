package com.shashank.expense_splitter.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.shashank.expense_splitter.entity.GroupMember;
import com.shashank.expense_splitter.entity.GroupRole;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    @EntityGraph(attributePaths = "group")
    List<GroupMember> findByUserIdAndGroupArchivedFalseOrderByIdAsc(Long userId);

    @EntityGraph(attributePaths = "user")
    List<GroupMember> findByGroupIdOrderByIdAsc(Long groupId);

    Optional<GroupMember> findByGroupIdAndUserId(Long groupId, Long userId);

    boolean existsByGroupIdAndUserId(Long groupId, Long userId);

    long countByGroupIdAndRole(Long groupId, GroupRole role);
}
