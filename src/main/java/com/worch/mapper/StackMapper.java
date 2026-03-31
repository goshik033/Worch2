package com.worch.mapper;

import com.worch.model.dto.response.StackResponse;
import com.worch.model.entity.Stack;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StackMapper {

    StackResponse toDto(Stack entity);
}
