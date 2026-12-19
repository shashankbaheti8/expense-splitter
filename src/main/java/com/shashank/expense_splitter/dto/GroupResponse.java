package com.shashank.expense_splitter.dto;

import java.util.List;

public record GroupResponse(Long id, String name, boolean archived, List<MemberResponse> members) {
}
