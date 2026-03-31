package com.worch.model.dto.request.choice;

import com.worch.model.enums.ChoiceStatus;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateChoiceRequest(

        @NotNull(message = "Поле 'title' обязательно для заполнения")
        String title,

        String description,

        UUID channelId,

        String imageUrl,

        @NotNull(message = "Поле 'personal' обязательно для заполнения")
        boolean personal,

        OffsetDateTime deadline


) {
}
