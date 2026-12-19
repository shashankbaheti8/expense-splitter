package com.shashank.expense_splitter.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shashank.expense_splitter.entity.Group;

public interface GroupRepository extends JpaRepository<Group, Long> {
}
