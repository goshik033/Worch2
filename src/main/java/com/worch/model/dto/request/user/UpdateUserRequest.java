package com.worch.model.dto.request.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Некорректный номер телефона")
        String phone,

        @Size(max = 50, message = "Логин должен содержать не более 50 символов")
        String login,

        @Email(message = "Некорректный email")
        String email,

        @Size(max = 50, message = "Имя должно содержать не более 50 символов")
        String firstName,

        @NotBlank(message = "Поле 'lastName' обязательно для заполнения")
        String lastName
) {
}
