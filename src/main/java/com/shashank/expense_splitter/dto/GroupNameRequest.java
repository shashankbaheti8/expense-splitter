package com.shashank.expense_splitter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GroupNameRequest(
        @NotBlank(message = "Group name is required")
        @Size(max = 100, message = "Group name can be at most 100 characters")
        String name) {
}
