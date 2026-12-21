package com.shashank.expense_splitter.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.shashank.expense_splitter.entity.Group;

import jakarta.persistence.LockModeType;

public interface GroupRepository extends JpaRepository<Group, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Group> findWithLockById(Long id);
}
