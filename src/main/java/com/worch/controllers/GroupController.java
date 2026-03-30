package com.worch.controllers;

import com.worch.mapper.GroupMapper;
import com.worch.model.dto.request.CreateGroupRequest;
import com.worch.model.dto.request.UpdateGroupRequest;
import com.worch.model.dto.response.GroupResponse;
import com.worch.model.entity.Group;
import com.worch.service.GroupService;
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
public class GroupController {

    private final GroupService groupService;
    private final GroupMapper groupMapper;


    @GetMapping("/{id}")
    @PreAuthorize("@groupSecurity.canAccess(#id, authentication.name)")
    public ResponseEntity<GroupResponse> getGroup(@PathVariable UUID id,
                                                  Authentication authentication) {
        return ResponseEntity.ok(groupMapper.toDto(groupService.getById(id, authentication.getName())));
    }

    @PostMapping
    public ResponseEntity<GroupResponse> createGroup(@RequestBody @Valid CreateGroupRequest request,
                                                     Authentication authentication) {
        Group group = groupService.create(request, authentication.getName());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(groupMapper.toDto(group));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@groupSecurity.canAccess(#id, authentication.name)")
    public ResponseEntity<GroupResponse> updateGroup(@PathVariable UUID id,
                                                     @RequestBody @Valid UpdateGroupRequest request,
                                                     Authentication authentication) {
        Group group = groupService.update(id, request, authentication.getName());
        return ResponseEntity.ok(groupMapper.toDto(group));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@groupSecurity.canAccess(#id, authentication.name)")
    public ResponseEntity<Void> deleteGroup(@PathVariable UUID id,
                                            Authentication authentication) {
        groupService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}