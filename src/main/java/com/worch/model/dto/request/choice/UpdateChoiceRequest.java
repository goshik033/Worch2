package com.worch.model.dto.request.choice;

import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record UpdateChoiceRequest(
        @NotNull(message = "Поле 'title' обязательно для заполнения")
        String title,

        String description,

        String imageUrl,

        Boolean personal,

        OffsetDateTime deadline


) {
}
