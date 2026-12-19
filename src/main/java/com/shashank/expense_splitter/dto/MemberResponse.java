package com.shashank.expense_splitter.dto;

import com.shashank.expense_splitter.entity.GroupRole;

public record MemberResponse(Long userId, String name, String email, GroupRole role) {
}
