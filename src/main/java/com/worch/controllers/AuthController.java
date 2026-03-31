package com.worch.controllers;

import com.worch.mapper.UserMapper;
import com.worch.model.dto.request.LoginRequest;
import com.worch.model.dto.request.LogoutRequest;
import com.worch.model.dto.request.RegisterRequest;
import com.worch.model.dto.request.user.UpdateUserPasswordRequest;
import com.worch.model.dto.request.user.UpdateUserRequest;
import com.worch.model.dto.response.ErrorResponse;
import com.worch.model.dto.response.LoginResponse;
import com.worch.model.dto.response.SuccessResponse;
import com.worch.model.dto.response.UserResponse;
import com.worch.model.entity.User;
import com.worch.service.AuthService;
import com.worch.service.SessionService;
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
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Операции аутентификации и управления текущим пользователем")
public class AuthController {

    private final AuthService authService;
    private final SessionService sessionService;
    private final UserMapper userMapper;

    @Operation(
            summary = "Регистрация пользователя",
            description = "Создаёт нового пользователя в системе"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Пользователь успешно зарегистрирован",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Логин, почта или телефон уже заняты",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody @Valid RegisterRequest request) {
        User user = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userMapper.toDto(user));
    }

    @Operation(
            summary = "Изменение пароля текущего пользователя",
            description = "Обновляет пароль авторизованного пользователя в системе аутентификации",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пароль успешно обновлён",
                    content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация или переданы неверные данные",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Ошибка сервера аутентификации",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PatchMapping("/password")
    public ResponseEntity<SuccessResponse> updatePassword(
            Authentication authentication,
            @RequestBody @Valid UpdateUserPasswordRequest request
    ) {

        authService.updatePassword(authentication.getName(), request);
        return ResponseEntity.ok(new SuccessResponse("Пароль успешно обновлён"));
    }


    @Operation(
            summary = "Обновление текущего пользователя",
            description = "Обновляет данные авторизованного пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Данные пользователя успешно обновлены",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Почта или телефон уже заняты",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Ошибка сервера аутентификации",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(
            Authentication authentication,
            @RequestBody @Valid UpdateUserRequest request
    ) {
        User user = authService.updateCurrentUser(authentication.getName(), request);
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    @Operation(
            summary = "Авторизация пользователя",
            description = "Выполняет вход пользователя и возвращает access и refresh токены"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный вход в систему",
                    content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "401", description = "Неверные учетные данные",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Сервер аутентификации недоступен",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Выход пользователя",
            description = "Завершает сессию пользователя по refresh token"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь успешно вышел из системы",
                    content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Сессия недействительна или уже завершена",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Временная ошибка сервера",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PostMapping("/logout")
    public ResponseEntity<SuccessResponse> logout(@RequestBody @Valid LogoutRequest request,
                                                  Authentication authentication) {
        sessionService.logout(request.refreshToken());
        return ResponseEntity.ok(new SuccessResponse("Вы успешно вышли из системы"));
    }
}
