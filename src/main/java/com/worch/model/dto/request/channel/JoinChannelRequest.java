package com.worch.model.dto.request.channel;

import jakarta.validation.constraints.NotBlank;

public record JoinChannelRequest(
        @NotBlank(message = "Пароль обязателен")
        String password
) {
}