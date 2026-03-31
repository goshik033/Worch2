package com.worch.model.dto.response;

import java.util.UUID;

public record ChannelMemberResponse(
        UUID userId,
        String login,
        String firstName,
        String lastName,
        UUID roleId,
        String roleName
) {
}