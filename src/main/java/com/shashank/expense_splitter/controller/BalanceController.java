package com.shashank.expense_splitter.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.shashank.expense_splitter.dto.BalanceResponse;
import com.shashank.expense_splitter.dto.OverallBalanceResponse;
import com.shashank.expense_splitter.dto.SuggestedPaymentResponse;
import com.shashank.expense_splitter.service.BalanceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BalanceController {

    private final BalanceService balanceService;

    @GetMapping("/groups/{groupId}/balances")
    public List<BalanceResponse> balances(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId) {
        return balanceService.forGroup(userId(jwt), groupId);
    }

    @GetMapping("/groups/{groupId}/balances/suggested-payments")
    public List<SuggestedPaymentResponse> suggestedPayments(@AuthenticationPrincipal Jwt jwt,
                                                            @PathVariable Long groupId) {
        return balanceService.suggestedPayments(userId(jwt), groupId);
    }

    @GetMapping("/users/me/balance")
    public OverallBalanceResponse overall(@AuthenticationPrincipal Jwt jwt) {
        return balanceService.overall(userId(jwt));
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
