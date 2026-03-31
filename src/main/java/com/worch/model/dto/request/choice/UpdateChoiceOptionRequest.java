package com.worch.model.dto.request.choice;

import jakarta.validation.constraints.PositiveOrZero;

public record UpdateChoiceOptionRequest(
        String text,
        @PositiveOrZero(message = "Позиция не может быть отрицательной")
        Integer position
) {
}