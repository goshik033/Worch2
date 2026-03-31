package com.worch.mapper;


import com.worch.model.dto.response.ChannelResponse;
import com.worch.model.entity.Channel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChannelMapper {

    ChannelResponse toDto(Channel channel);
}
