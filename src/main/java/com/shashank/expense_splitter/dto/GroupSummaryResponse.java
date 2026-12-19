package com.shashank.expense_splitter.dto;

import com.shashank.expense_splitter.entity.GroupRole;

public record GroupSummaryResponse(Long id, String name, GroupRole myRole) {
}
