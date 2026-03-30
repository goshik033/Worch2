package com.worch.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateGroupRequest(
        @NotBlank(message = "Название группы обязательно")
        @Size(max = 100, message = "Название группы не должно превышать 100 символов")
        String name
) {
}
