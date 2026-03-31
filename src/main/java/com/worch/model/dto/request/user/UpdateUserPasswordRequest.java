package com.worch.model.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserPasswordRequest(
        @NotBlank(message = "Поле 'password' обязательно для заполнения")
        @Size(min = 8 , message = "Пароль должен содержать не менее 8 символов")
        String password
) {
}
