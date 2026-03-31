package com.worch.model.dto.request.choice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateChoiceOptionRequest(
        @NotBlank(message = "Текст варианта обязателен")
        String text,

        @NotNull(message = "Позиция обязательна")
        @PositiveOrZero(message = "Позиция не может быть отрицательной")
        Integer position
) {
}