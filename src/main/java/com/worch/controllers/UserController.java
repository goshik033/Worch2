package com.worch.controllers;

import com.worch.mapper.UserMapper;
import com.worch.model.dto.response.ErrorResponse;
import com.worch.model.dto.response.UserResponse;
import com.worch.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Операции для работы с пользователями")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @Operation(
            summary = "Получить текущего пользователя",
            description = "Возвращает профиль текущего авторизованного пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь успешно получен",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(Authentication authentication) {

        UserResponse user = userMapper.toDto(userService.getByLogin(authentication.getName()));
        return ResponseEntity.ok(user);
    }

    @Operation(
            summary = "Получить пользователя по id",
            description = "Возвращает пользователя по его идентификатору"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь успешно получен",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {

        UserResponse user = userMapper.toDto(userService.getById(id));
        return ResponseEntity.ok(user);
    }

    @Operation(
            summary = "Поиск пользователей",
            description = "Ищет пользователей по строке поиска"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результаты поиска успешно получены",
                    content = @Content(schema = @Schema(implementation = UserResponse.class)))
    })

    @GetMapping("/search")
    public ResponseEntity<Page<UserResponse>> searchUsers(@RequestParam String q, Pageable pageable) {

        Page<UserResponse> users = userService.search(q,  pageable).map(userMapper::toDto);
        return ResponseEntity.ok(users);
    }

    @Operation(
            summary = "Получить список пользователей",
            description = "Возвращает страницу со всеми пользователями"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список пользователей успешно получен",
                    content = @Content(schema = @Schema(implementation = UserResponse.class)))
    })

    @GetMapping
    public ResponseEntity<Page<UserResponse>> getAll(Pageable pageable) {

        Page<UserResponse> users = userService.getAll( pageable).map(userMapper::toDto);
        return ResponseEntity.ok(users);
    }
}
