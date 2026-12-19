package com.shashank.expense_splitter.dto;

import java.util.Map;

public record ErrorResponse(int status, String message, Map<String, String> errors) {
}
