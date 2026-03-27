package com.worch.model.dto.request.channel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateChannelPasswordRequest(
        @NotBlank(message = "Пароль обязателен")
        @Size(min = 8, max = 255, message = "Пароль должен содержать от 8 до 255 символов")
        String password
) {
}
