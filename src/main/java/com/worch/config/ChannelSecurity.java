package com.worch.config;

import com.worch.repository.ChannelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ChannelSecurity {

    private final ChannelRepository channelRepository;

    public boolean canEdit(UUID channelId, String login) {
        return channelRepository.findById(channelId)
                .map(channel -> channel.getOwner().getLogin().equals(login))
                .orElse(false);
    }
}