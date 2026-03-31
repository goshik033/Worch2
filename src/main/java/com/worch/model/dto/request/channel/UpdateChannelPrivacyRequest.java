package com.worch.model.dto.request.channel;

import jakarta.validation.constraints.Size;

public record UpdateChannelPrivacyRequest(
        boolean isPrivate,

        @Size(min = 8, max = 255, message = "Пароль должен содержать от 8 до 255 символов")
        String password
) {
}