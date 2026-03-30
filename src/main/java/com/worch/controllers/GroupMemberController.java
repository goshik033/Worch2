package com.worch.controllers;

import com.worch.model.dto.request.AddUserToGroupRequest;
import com.worch.model.dto.response.GroupMemberResponse;
import com.worch.model.entity.User;
import com.worch.service.GroupMemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/groups")
public class GroupMemberController {

    private final GroupMemberService groupMemberService;

    @PostMapping("/{id}/members")
    @PreAuthorize("@groupSecurity.canAccess(#id, authentication.name)")
    public ResponseEntity<GroupMemberResponse> addUserToGroup(@PathVariable UUID id,
                                                              @RequestBody @Valid AddUserToGroupRequest request,
                                                              Authentication authentication) {
        User user = groupMemberService.addUserToGroup(id, request, authentication.getName());

        GroupMemberResponse groupMemberResponse = new GroupMemberResponse(
                user.getId(),
                user.getLogin(),
                user.getFirstName(),
                user.getLastName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(groupMemberResponse);
    }

    @DeleteMapping("/{id}/members/{userId}")
    @PreAuthorize("@groupSecurity.canAccess(#id, authentication.name)")
    public ResponseEntity<Void> removeUserFromGroup(@PathVariable UUID id,
                                                    @PathVariable UUID userId,
                                                    Authentication authentication) {
        groupMemberService.removeUserFromGroup(id, userId, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}