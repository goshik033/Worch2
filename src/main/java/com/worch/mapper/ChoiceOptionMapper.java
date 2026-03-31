package com.worch.mapper;

import com.worch.model.dto.response.ChoiceOptionResponse;
import com.worch.model.entity.ChoiceOption;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChoiceOptionMapper {
    ChoiceOptionResponse toDto(ChoiceOption choiceOption);
}
