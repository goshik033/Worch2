package com.worch.model.dto.request.choice;

import com.worch.model.enums.ChoiceStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeChoiceStatusRequest (
        @NotNull(message = "Поле 'status' обязательно для заполнения")
        ChoiceStatus status
){

}
