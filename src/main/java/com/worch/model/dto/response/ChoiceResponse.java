package com.worch.model.dto.response;

import com.worch.model.enums.ChoiceStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ChoiceResponse(
        UUID id,
        String title,
        String description,
        UUID channelId,
        String imageUrl,
        boolean personal,
        ChoiceStatus status,
        OffsetDateTime deadline,
        OffsetDateTime createdAt
) {
}
