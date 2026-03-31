package com.worch.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.worch.exceptions.InvalidEnumValueException;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum ChoiceStatus {
    ACTIVE,
    CLOSED,
    ARCHIVED;

    @JsonCreator
    public static ChoiceStatus fromString(String status) {
        if (status == null) {
            throw new InvalidEnumValueException(
                    "Status must not be null",
                    null,
                    ChoiceStatus.class
            );
        }
        try {
            return ChoiceStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidEnumValueException(
                    "Invalid status value: '" + status + "'. Supported values: " +
                            String.join(", ", Arrays.stream(ChoiceStatus.values()).map(Enum::name).toList()),
                    status,
                    ChoiceStatus.class
            );
        }
    }

}