package com.worch.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Поле 'phone' обязательно для заполнения")
        @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Некорректный номер телефона")
        String phone,

        @NotBlank(message = "Поле 'login' обязательно для заполнения")
        @Size(max = 50, message = "Логин должен содержать не более 50 символов")
        String login,

        @NotBlank(message = "Поле 'password' обязательно для заполнения")
        @Size(min = 8 , message = "Пароль должен содержать не менее 8 символов")
        String password,

        @Email(message = "Некорректный email")
        @NotBlank(message = "Поле 'email' обязательно для заполнения")
        String email,

        @NotBlank(message = "Поле 'firstName' обязательно для заполнения")
        @Size(max = 50, message = "Имя должно содержать не более 50 символов")
        String firstName,

        @NotBlank(message = "Поле 'lastName' обязательно для заполнения")
        @Size(max = 50, message = "Фамилия должна содержать не более 50 символов")
        String lastName
) {
}
