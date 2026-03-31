package com.worch.model.dto.response;

import java.util.UUID;

public record GroupMemberResponse(
        UUID id,
        String login,
        String firstName,
        String lastName
) {
}
