package com.shashank.expense_splitter.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.shashank.expense_splitter.dto.AddMemberRequest;
import com.shashank.expense_splitter.dto.GroupNameRequest;
import com.shashank.expense_splitter.dto.GroupResponse;
import com.shashank.expense_splitter.dto.GroupSummaryResponse;
import com.shashank.expense_splitter.service.GroupService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse create(@AuthenticationPrincipal Jwt jwt,
                                @Valid @RequestBody GroupNameRequest request) {
        return groupService.create(userId(jwt), request);
    }

    @GetMapping
    public List<GroupSummaryResponse> listMine(@AuthenticationPrincipal Jwt jwt) {
        return groupService.listMine(userId(jwt));
    }

    @GetMapping("/{groupId}")
    public GroupResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId) {
        return groupService.get(userId(jwt), groupId);
    }

    @PutMapping("/{groupId}")
    public GroupResponse rename(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId,
                                @Valid @RequestBody GroupNameRequest request) {
        return groupService.rename(userId(jwt), groupId, request);
    }

    @PostMapping("/{groupId}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId) {
        groupService.archive(userId(jwt), groupId);
    }

    @PostMapping("/{groupId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse addMember(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId,
                                   @Valid @RequestBody AddMemberRequest request) {
        return groupService.addMember(userId(jwt), groupId, request);
    }

    @DeleteMapping("/{groupId}/members/{memberUserId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@AuthenticationPrincipal Jwt jwt, @PathVariable Long groupId,
                             @PathVariable Long memberUserId) {
        groupService.removeMember(userId(jwt), groupId, memberUserId);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
