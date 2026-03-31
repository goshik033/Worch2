package com.worch.repository;

import com.worch.model.entity.ChannelUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChannelUserRepository extends JpaRepository<ChannelUser, UUID> {

    boolean existsByChannelIdAndUserId(UUID channelId, UUID userId);

    Optional<ChannelUser> findByChannelIdAndUserId(UUID channelId, UUID userId);

    List<ChannelUser> findAllByChannelId(UUID channelId);
}