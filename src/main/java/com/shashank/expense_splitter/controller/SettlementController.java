package com.shashank.expense_splitter.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.shashank.expense_splitter.dto.SettlementRequest;
import com.shashank.expense_splitter.dto.SettlementResponse;
import com.shashank.expense_splitter.service.SettlementService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/groups/{groupId}/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SettlementResponse record(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId,
                                     @Valid @RequestBody SettlementRequest request) {
        return settlementService.record(userId(jwt), groupId, request);
    }

    @GetMapping
    public List<SettlementResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId) {
        return settlementService.list(userId(jwt), groupId);
    }

    @DeleteMapping("/{settlementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId,
                       @PathVariable Long settlementId) {
        settlementService.delete(userId(jwt), groupId, settlementId);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
