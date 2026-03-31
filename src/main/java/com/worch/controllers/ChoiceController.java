package com.worch.controllers;

import com.worch.mapper.ChoiceMapper;
import com.worch.model.dto.request.choice.ChangeChoiceStatusRequest;
import com.worch.model.dto.request.choice.CreateChoiceRequest;
import com.worch.model.dto.request.choice.UpdateChoiceRequest;
import com.worch.model.dto.response.ChoiceResponse;
import com.worch.model.dto.response.ErrorResponse;
import com.worch.model.entity.Choice;
import com.worch.service.ChoiceService;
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
@RequestMapping("/api/v1/choices")
@RequiredArgsConstructor
@Tag(name = "Choices", description = "Операции для работы с choices")
public class ChoiceController {

    private final ChoiceService choiceService;
    private final ChoiceMapper choiceMapper;

    @Operation(
            summary = "Получить choice по id",
            description = "Возвращает choice по его идентификатору"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Choice успешно найден",
                    content = @Content(schema = @Schema(implementation = ChoiceResponse.class))),
            @ApiResponse(responseCode = "404", description = "Choice не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/{id}")
    public ResponseEntity<ChoiceResponse> getById(@PathVariable UUID id) {
        Choice choice = choiceService.getById(id);
        return ResponseEntity.ok(choiceMapper.toDto(choice));
    }


    @Operation(
            summary = "Создать choice",
            description = "Создаёт новый choice от имени текущего пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Choice успешно создан",
                    content = @Content(schema = @Schema(implementation = ChoiceResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных или некорректная бизнес-логика",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь или канал не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PostMapping
    public ResponseEntity<ChoiceResponse> create(@RequestBody @Valid CreateChoiceRequest request,
                                                 Authentication authentication) {
        Choice choice = choiceService.create(request, authentication.getName());
        return ResponseEntity
                .created(URI.create("/api/v1/choices/" + choice.getId()))
                .body(choiceMapper.toDto(choice));
    }

    @Operation(
            summary = "Обновить choice",
            description = "Обновляет основные данные choice",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Choice успешно обновлён",
                    content = @Content(schema = @Schema(implementation = ChoiceResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных или некорректная бизнес-логика",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Choice не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PatchMapping("/{id}")
    @PreAuthorize("@choiceSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChoiceResponse> update(@PathVariable UUID id,
                                                 @RequestBody @Valid UpdateChoiceRequest request) {
        Choice choice = choiceService.update(id, request);
        return ResponseEntity.ok(choiceMapper.toDto(choice));
    }

    @Operation(
            summary = "Изменить статус choice",
            description = "Обновляет статус существующего choice",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Статус choice успешно обновлён",
                    content = @Content(schema = @Schema(implementation = ChoiceResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректный статус или ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Choice не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PatchMapping("/{id}/status")
    @PreAuthorize("@choiceSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChoiceResponse> updateStatus(@PathVariable UUID id,
                                                       @RequestBody @Valid ChangeChoiceStatusRequest request) {
        Choice choice = choiceService.updateStatus(id, request);
        return ResponseEntity.ok(choiceMapper.toDto(choice));
    }

    @Operation(
            summary = "Удалить choice",
            description = "Удаляет choice по id",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Choice успешно удалён"),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Choice не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @DeleteMapping("/{id}")
    @PreAuthorize("@choiceSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        choiceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<ChoiceResponse>> getAll(Pageable pageable) {
        Page<ChoiceResponse> response = choiceService.getAll(pageable)
                .map(choiceMapper::toDto);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Получить choices текущего пользователя",
            description = "Возвращает страницу choices, созданных текущим пользователем",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список choices пользователя успешно получен",
                    content = @Content(schema = @Schema(implementation = ChoiceResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/me")
    public ResponseEntity<Page<ChoiceResponse>> getMyChoices(Authentication authentication,
                                                             Pageable pageable) {
        Page<ChoiceResponse> response = choiceService.getAllUserChoices(authentication.getName(), pageable)
                .map(choiceMapper::toDto);
        return ResponseEntity.ok(response);
    }
}