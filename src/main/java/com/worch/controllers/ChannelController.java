package com.worch.controllers;


import com.worch.mapper.ChannelMapper;
import com.worch.model.dto.request.channel.CreateChannelRequest;
import com.worch.model.dto.request.channel.UpdateChannelPasswordRequest;
import com.worch.model.dto.request.channel.UpdateChannelPrivacyRequest;
import com.worch.model.dto.request.channel.UpdateChannelRequest;
import com.worch.model.dto.response.ChannelResponse;
import com.worch.model.dto.response.ErrorResponse;
import com.worch.model.entity.Channel;
import com.worch.service.ChannelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/channels")
@RequiredArgsConstructor
@Tag(name = "Channels", description = "Операции для работы с каналами")
public class ChannelController {
    private final ChannelService channelService;
    private final ChannelMapper channelMapper;

    @Operation(
            summary = "Получить канал по id",
            description = "Возвращает канал по его идентификатору"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Канал успешно найден",
                    content = @Content(schema = @Schema(implementation = ChannelResponse.class))),
            @ApiResponse(responseCode = "404", description = "Канал не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/{id}")
    public ResponseEntity<ChannelResponse> getChannelById(@PathVariable UUID id) {

        Channel channel = channelService.getById(id);
        return ResponseEntity.ok(channelMapper.toDto(channel));
    }

    @Operation(
            summary = "Создать канал",
            description = "Создаёт новый канал от имени авторизованного пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Канал успешно создан",
                    content = @Content(schema = @Schema(implementation = ChannelResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PostMapping
    public ResponseEntity<ChannelResponse> createChannel(@Valid @RequestBody CreateChannelRequest request,
                                                         Authentication authentication) {
        Channel channel = channelService.create(authentication.getName(), request);
        ChannelResponse response = channelMapper.toDto(channel);

        URI location = URI.create("/api/v1/channels/" + channel.getId());

        return ResponseEntity.created(location).body(response);
    }

    @Operation(
            summary = "Удалить канал",
            description = "Удаляет канал, если текущий пользователь является его владельцем",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Канал успешно удалён"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Канал не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @DeleteMapping("/{id}")
    @PreAuthorize("@channelSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<Void> deleteChannelById(@PathVariable UUID id) {
        channelService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Обновить канал",
            description = "Обновляет основные данные канала",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Канал успешно обновлён",
                    content = @Content(schema = @Schema(implementation = ChannelResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Канал не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PatchMapping("/{id}")
    @PreAuthorize("@channelSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChannelResponse> updateChannel(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateChannelRequest request
    ) {
        Channel channel = channelService.update(id, request);
        ChannelResponse response = channelMapper.toDto(channel);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Обновить приватность канала",
            description = "Изменяет настройки приватности канала",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Приватность канала успешно обновлена",
                    content = @Content(schema = @Schema(implementation = ChannelResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Канал не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PatchMapping("/{id}/privacy")
    @PreAuthorize("@channelSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChannelResponse> updateChannelPrivacy(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateChannelPrivacyRequest request
    ) {
        Channel channel = channelService.updatePrivacy(id, request);
        ChannelResponse response = channelMapper.toDto(channel);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Обновить пароль канала",
            description = "Изменяет пароль канала",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пароль канала успешно обновлён",
                    content = @Content(schema = @Schema(implementation = ChannelResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Канал не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PatchMapping("/{id}/password")
    @PreAuthorize("@channelSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChannelResponse> updateChannelPassword(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateChannelPasswordRequest request
    ) {
        Channel channel = channelService.updatePassword(id, request);
        ChannelResponse response = channelMapper.toDto(channel);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<ChannelResponse>> getAllChannels(Pageable pageable) {
        Page<ChannelResponse> response = channelService.getAll(pageable)
                .map(channelMapper::toDto);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Поиск каналов",
            description = "Ищет каналы по строке поиска"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результаты поиска успешно получены",
                    content = @Content(schema = @Schema(implementation = ChannelResponse.class)))
    })

    @GetMapping("/search")
    public ResponseEntity<Page<ChannelResponse>> searchChannels(
            @RequestParam String q,
            Pageable pageable
    ) {
        Page<ChannelResponse> response = channelService.search(q, pageable)
                .map(channelMapper::toDto);
        return ResponseEntity.ok(response);
    }
}
