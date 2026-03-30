package com.worch.model.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AddUserToGroupRequest(
        @NotNull(message = "userId обязателен")
        UUID userId
) {
}