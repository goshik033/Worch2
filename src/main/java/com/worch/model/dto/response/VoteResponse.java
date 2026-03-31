package com.worch.model.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record VoteResponse(
        UUID id,
        UUID choiceId,
        UUID optionId,
        UUID userId,
        OffsetDateTime votedAt
) {
}