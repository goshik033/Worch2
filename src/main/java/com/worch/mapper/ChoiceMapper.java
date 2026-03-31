package com.worch.mapper;

import com.worch.model.dto.response.ChoiceResponse;
import com.worch.model.entity.Choice;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChoiceMapper {
    ChoiceResponse toDto(Choice choice);
}
