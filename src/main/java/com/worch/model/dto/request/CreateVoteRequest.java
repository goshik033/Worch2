package com.worch.model.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateVoteRequest(
        @NotNull(message = "optionId обязателен")
        UUID optionId
) {
}