package com.shashank.expense_splitter.controller;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.shashank.expense_splitter.dto.ExpensePageResponse;
import com.shashank.expense_splitter.dto.ExpenseRequest;
import com.shashank.expense_splitter.dto.ExpenseResponse;
import com.shashank.expense_splitter.service.ExpenseService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/groups/{groupId}/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse add(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId,
                               @Valid @RequestBody ExpenseRequest request) {
        return expenseService.add(userId(jwt), groupId, request);
    }

    @GetMapping
    public ExpensePageResponse search(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId,
                                      @RequestParam(required = false) String search,
                                      @RequestParam(required = false) LocalDate from,
                                      @RequestParam(required = false) LocalDate to,
                                      @RequestParam(required = false) Long memberId,
                                      @RequestParam(defaultValue = "0") int page) {
        return expenseService.search(userId(jwt), groupId, search, from, to, memberId, page);
    }

    @GetMapping("/{expenseId}")
    public ExpenseResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId,
                               @PathVariable Long expenseId) {
        return expenseService.get(userId(jwt), groupId, expenseId);
    }

    @PutMapping("/{expenseId}")
    public ExpenseResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId,
                                  @PathVariable Long expenseId,
                                  @Valid @RequestBody ExpenseRequest request) {
        return expenseService.update(userId(jwt), groupId, expenseId, request);
    }

    @DeleteMapping("/{expenseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId,
                       @PathVariable Long expenseId) {
        expenseService.delete(userId(jwt), groupId, expenseId);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
