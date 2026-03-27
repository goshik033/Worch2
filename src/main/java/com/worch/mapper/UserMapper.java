package com.worch.mapper;

import com.worch.model.dto.request.RegisterRequest;
import com.worch.model.dto.response.UserResponseDto;
import com.worch.model.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toEntity(RegisterRequest dto);

    UserResponseDto toDto(User user);
}