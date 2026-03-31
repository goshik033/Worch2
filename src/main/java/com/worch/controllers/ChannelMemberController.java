package com.worch.controllers;

import com.worch.model.dto.request.channel.AddUserToChannelRequest;
import com.worch.model.dto.request.channel.JoinChannelRequest;
import com.worch.model.dto.response.ChannelMemberResponse;
import com.worch.model.dto.response.ErrorResponse;
import com.worch.model.entity.ChannelUser;
import com.worch.service.ChannelMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/channels")
@RequiredArgsConstructor
public class ChannelMemberController {

    private final ChannelMemberService channelMemberService;

    @Operation(
            summary = "Добавить пользователя в канал",
            description = "Добавляет пользователя в канал с указанной ролью. Доступно владельцу канала",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Пользователь успешно добавлен в канал",
                    content = @Content(schema = @Schema(implementation = ChannelMemberResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или пользователь уже состоит в канале",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Канал, пользователь или роль не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PostMapping("/{id}/members")
    @PreAuthorize("@channelSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChannelMemberResponse> addUserToChannel(
            @PathVariable UUID id,
            @RequestBody @Valid AddUserToChannelRequest request
    ) {
        ChannelUser channelUser = channelMemberService.addUserToChannel(id, request);

        ChannelMemberResponse response = new ChannelMemberResponse(
                channelUser.getUser().getId(),
                channelUser.getUser().getLogin(),
                channelUser.getUser().getFirstName(),
                channelUser.getUser().getLastName(),
                channelUser.getRole().getId(),
                channelUser.getRole().getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Удалить пользователя из канала",
            description = "Удаляет пользователя из канала. Доступно владельцу канала",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Пользователь успешно удалён из канала"),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Канал или участник не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @DeleteMapping("/{id}/members/{userId}")
    @PreAuthorize("@channelSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<Void> removeUserFromChannel(
            @PathVariable UUID id,
            @PathVariable UUID userId
    ) {
        channelMemberService.removeUserFromChannel(id, userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Получить список участников канала",
            description = "Возвращает список участников канала с их ролями"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список участников успешно получен",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ChannelMemberResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Канал не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/{id}/members")
    public ResponseEntity<List<ChannelMemberResponse>> getChannelMembers(@PathVariable UUID id) {
        List<ChannelMemberResponse> response = channelMemberService.getMembers(id)
                .stream()
                .map(channelUser -> new ChannelMemberResponse(
                        channelUser.getUser().getId(),
                        channelUser.getUser().getLogin(),
                        channelUser.getUser().getFirstName(),
                        channelUser.getUser().getLastName(),
                        channelUser.getRole().getId(),
                        channelUser.getRole().getName()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Вступить в канал",
            description = "Позволяет авторизованному пользователю вступить в приватный канал по паролю",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь успешно вступил в канал",
                    content = @Content(schema = @Schema(implementation = ChannelMemberResponse.class))),
            @ApiResponse(responseCode = "400", description = "Неверный пароль, пользователь уже состоит в канале или переданы некорректные данные",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Канал или пользователь не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PostMapping("/{id}/join")
    public ResponseEntity<ChannelMemberResponse> joinChannel(
            @PathVariable UUID id,
            @RequestBody @Valid JoinChannelRequest request,
            Authentication authentication
    ) {
        ChannelUser channelUser = channelMemberService.joinPrivateChannel(id, authentication.getName(), request);

        ChannelMemberResponse response = new ChannelMemberResponse(
                channelUser.getUser().getId(),
                channelUser.getUser().getLogin(),
                channelUser.getUser().getFirstName(),
                channelUser.getUser().getLastName(),
                channelUser.getRole().getId(),
                channelUser.getRole().getName()
        );

        return ResponseEntity.ok(response);
    }
}