package com.worch.model.dto.request.channel;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddUserToChannelRequest(
        @NotNull(message = "userId обязателен")
        UUID userId,

        @NotNull(message = "roleId обязателен")
        UUID roleId
) {
}