package com.worch.mapper;

import com.worch.model.dto.response.GroupResponse;
import com.worch.model.entity.Group;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GroupMapper {

    GroupResponse toDto(Group group);
}
