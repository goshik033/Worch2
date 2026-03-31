package com.worch.controllers;

import com.worch.mapper.ChoiceOptionMapper;
import com.worch.model.dto.request.choice.CreateChoiceOptionRequest;
import com.worch.model.dto.request.choice.UpdateChoiceOptionRequest;
import com.worch.model.dto.response.ChoiceOptionResponse;
import com.worch.model.dto.response.ErrorResponse;
import com.worch.model.entity.ChoiceOption;
import com.worch.service.ChoiceOptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/choices")
@RequiredArgsConstructor
@Tag(name = "Choice Options", description = "Операции для работы с вариантами ответа choice")
public class ChoiceOptionController {

    private final ChoiceOptionService choiceOptionService;
    private final ChoiceOptionMapper choiceOptionMapper;

    @Operation(
            summary = "Создать вариант ответа",
            description = "Добавляет новый вариант ответа к choice",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Вариант ответа успешно создан",
                    content = @Content(schema = @Schema(implementation = ChoiceOptionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или позиция уже занята",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Choice не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PostMapping("/{id}/options")
    @PreAuthorize("@choiceSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChoiceOptionResponse> createOption(
            @PathVariable UUID id,
            @RequestBody @Valid CreateChoiceOptionRequest request
    ) {
        ChoiceOption option = choiceOptionService.create(id, request);

        ChoiceOptionResponse response = choiceOptionMapper.toDto(option);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .location(URI.create("/api/v1/choices/" + id + "/options/" + option.getId()))
                .body(response);
    }

    @Operation(
            summary = "Получить список вариантов ответа",
            description = "Возвращает все варианты ответа для указанного choice"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список вариантов ответа успешно получен",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ChoiceOptionResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Choice не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/{id}/options")
    public ResponseEntity<List<ChoiceOptionResponse>> getOptions(@PathVariable UUID id) {
        List<ChoiceOptionResponse> response = choiceOptionService.getAllByChoiceId(id)
                .stream()
                .map(choiceOptionMapper::toDto)
                .toList();

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Получить вариант ответа по id",
            description = "Возвращает конкретный вариант ответа для указанного choice"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Вариант ответа успешно найден",
                    content = @Content(schema = @Schema(implementation = ChoiceOptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Choice или вариант ответа не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/{id}/options/{optionId}")
    public ResponseEntity<ChoiceOptionResponse> getOptionById(
            @PathVariable UUID id,
            @PathVariable UUID optionId
    ) {
        ChoiceOption option = choiceOptionService.getById(id, optionId);

        return ResponseEntity.ok(choiceOptionMapper.toDto(option));
    }

    @Operation(
            summary = "Обновить вариант ответа",
            description = "Обновляет текст или позицию варианта ответа",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Вариант ответа успешно обновлён",
                    content = @Content(schema = @Schema(implementation = ChoiceOptionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или позиция уже занята",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Choice или вариант ответа не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PatchMapping("/{id}/options/{optionId}")
    @PreAuthorize("@choiceSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChoiceOptionResponse> updateOption(
            @PathVariable UUID id,
            @PathVariable UUID optionId,
            @RequestBody @Valid UpdateChoiceOptionRequest request
    ) {
        ChoiceOption option = choiceOptionService.update(id, optionId, request);

        return ResponseEntity.ok(choiceOptionMapper.toDto(option));
    }

    @Operation(
            summary = "Обновить вариант ответа",
            description = "Обновляет текст или позицию варианта ответа",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Вариант ответа успешно обновлён",
                    content = @Content(schema = @Schema(implementation = ChoiceOptionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или позиция уже занята",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Choice или вариант ответа не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @DeleteMapping("/{id}/options/{optionId}")
    @PreAuthorize("@choiceSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<Void> deleteOption(
            @PathVariable UUID id,
            @PathVariable UUID optionId
    ) {
        choiceOptionService.delete(id, optionId);
        return ResponseEntity.noContent().build();
    }
}