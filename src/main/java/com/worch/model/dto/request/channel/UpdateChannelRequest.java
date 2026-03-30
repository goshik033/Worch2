package com.worch.model.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateChannelRequest {
    @Size(max = 100, message = "Название канала должно содержать не более 100 символов")
    private String name;

    @Size(max = 1000, message = "Описание должно содержать не более 1000 символов")
    private String description;

    private Boolean isPrivate;

    @Size(min = 8, max = 255, message = "Пароль должен содержать от 8 до 255 символов")
    private String password;

    private Boolean ageRestricted;

}
