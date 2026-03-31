package com.worch.controllers;

import com.worch.model.dto.request.AddUserToGroupRequest;
import com.worch.model.dto.response.ErrorResponse;
import com.worch.model.dto.response.GroupMemberResponse;
import com.worch.model.entity.User;
import com.worch.service.GroupMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Group Members", description = "Операции для управления участниками групп")
public class GroupMemberController {

    private final GroupMemberService groupMemberService;

    @Operation(
            summary = "Добавить пользователя в группу",
            description = "Добавляет пользователя в группу текущего владельца",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Пользователь успешно добавлен в группу",
                    content = @Content(schema = @Schema(implementation = GroupMemberResponse.class))),
            @ApiResponse(responseCode = "400", description = "Пользователь уже состоит в группе или переданы некорректные данные",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав для изменения группы",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Группа или пользователь не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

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

    @Operation(
            summary = "Удалить пользователя из группы",
            description = "Удаляет пользователя из группы текущего владельца",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Пользователь успешно удалён из группы"),
            @ApiResponse(responseCode = "400", description = "Пользователь не состоит в группе",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав для изменения группы",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Группа не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @DeleteMapping("/{id}/members/{userId}")
    @PreAuthorize("@groupSecurity.canAccess(#id, authentication.name)")
    public ResponseEntity<Void> removeUserFromGroup(@PathVariable UUID id,
                                                    @PathVariable UUID userId,
                                                    Authentication authentication) {
        groupMemberService.removeUserFromGroup(id, userId, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}