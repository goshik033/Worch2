package com.worch.model.dto.request.channel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record UpdateChannelRequest(

        @Size(max = 100, message = "Название канала должно содержать не более 100 символов")
        String name,

        @Size(max = 1000, message = "Описание должно содержать не более 1000 символов")
        String description,

        boolean ageRestricted
) {
}
