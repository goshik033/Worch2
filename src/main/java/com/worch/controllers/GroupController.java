package com.worch.controllers;

import com.worch.mapper.GroupMapper;
import com.worch.model.dto.request.CreateGroupRequest;
import com.worch.model.dto.request.UpdateGroupRequest;
import com.worch.model.dto.response.ErrorResponse;
import com.worch.model.dto.response.GroupResponse;
import com.worch.model.entity.Group;
import com.worch.service.GroupService;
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
@Tag(name = "Groups", description = "Операции для работы с группами")
public class GroupController {

    private final GroupService groupService;
    private final GroupMapper groupMapper;

    @Operation(
            summary = "Получить группу по id",
            description = "Возвращает группу текущего пользователя по идентификатору",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Группа успешно найдена",
                    content = @Content(schema = @Schema(implementation = GroupResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав для доступа к группе",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Группа не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/{id}")
    @PreAuthorize("@groupSecurity.canAccess(#id, authentication.name)")
    public ResponseEntity<GroupResponse> getGroup(@PathVariable UUID id,
                                                  Authentication authentication) {
        return ResponseEntity.ok(groupMapper.toDto(groupService.getById(id, authentication.getName())));
    }

    @Operation(
            summary = "Создать группу",
            description = "Создаёт новую группу для текущего пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Группа успешно создана",
                    content = @Content(schema = @Schema(implementation = GroupResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Родительская группа не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PostMapping
    public ResponseEntity<GroupResponse> createGroup(@RequestBody @Valid CreateGroupRequest request,
                                                     Authentication authentication) {
        Group group = groupService.create(request, authentication.getName());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(groupMapper.toDto(group));
    }

    @Operation(
            summary = "Обновить группу",
            description = "Обновляет данные группы текущего пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Группа успешно обновлена",
                    content = @Content(schema = @Schema(implementation = GroupResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав для изменения группы",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Группа не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PutMapping("/{id}")
    @PreAuthorize("@groupSecurity.canAccess(#id, authentication.name)")
    public ResponseEntity<GroupResponse> updateGroup(@PathVariable UUID id,
                                                     @RequestBody @Valid UpdateGroupRequest request,
                                                     Authentication authentication) {
        Group group = groupService.update(id, request, authentication.getName());
        return ResponseEntity.ok(groupMapper.toDto(group));
    }

    @Operation(
            summary = "Удалить группу",
            description = "Удаляет группу текущего пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Группа успешно удалена"),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав для удаления группы",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Группа не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @DeleteMapping("/{id}")
    @PreAuthorize("@groupSecurity.canAccess(#id, authentication.name)")
    public ResponseEntity<Void> deleteGroup(@PathVariable UUID id,
                                            Authentication authentication) {
        groupService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}