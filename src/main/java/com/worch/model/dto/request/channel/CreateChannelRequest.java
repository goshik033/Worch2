package com.worch.model.dto.request.channel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record CreateChannelRequest(
        @NotBlank(message = "Название обязательно для заполнения")
        @Size(max = 100, message = "Название канала должно содержать не более 100 символов")
        String name,

        @Size(max = 1000, message = "Описание должно содержать не более 1000 символов")
        String description,

        boolean isPrivate,

        @Size(min = 8, max = 255, message = "Пароль должен содержать от 8 до 255 символов")
        String password,

        boolean ageRestricted
) {
}
