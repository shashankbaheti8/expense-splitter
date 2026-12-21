package com.shashank.expense_splitter.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shashank.expense_splitter.entity.Settlement;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    @EntityGraph(attributePaths = {"paidBy", "paidTo"})
    List<Settlement> findByGroupIdOrderByIdDesc(Long groupId);

    Optional<Settlement> findByIdAndGroupId(Long id, Long groupId);

    Optional<Settlement> findByGroupIdAndRequestId(Long groupId, UUID requestId);

    @Query("""
            select s.paidBy.id as userId, sum(s.amount) as total
            from Settlement s
            where s.group.id = :groupId
            group by s.paidBy.id""")
    List<UserTotal> totalSent(@Param("groupId") Long groupId);

    @Query("""
            select s.paidTo.id as userId, sum(s.amount) as total
            from Settlement s
            where s.group.id = :groupId
            group by s.paidTo.id""")
    List<UserTotal> totalReceived(@Param("groupId") Long groupId);

    @Query("""
            select s.group.id as groupId, sum(s.amount) as total
            from Settlement s
            where s.paidBy.id = :userId
            group by s.group.id""")
    List<GroupTotal> sentByUser(@Param("userId") Long userId);

    @Query("""
            select s.group.id as groupId, sum(s.amount) as total
            from Settlement s
            where s.paidTo.id = :userId
            group by s.group.id""")
    List<GroupTotal> receivedByUser(@Param("userId") Long userId);
}
