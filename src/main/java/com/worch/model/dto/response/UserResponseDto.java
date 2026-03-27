package com.worch.model.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserResponseDto(
        UUID id,
        String phone,
        String login,
        String email,
        String firstName,
        String lastName,
        OffsetDateTime createdAt
) {
}