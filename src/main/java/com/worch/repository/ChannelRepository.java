package com.worch.repository;

import com.worch.model.entity.Channel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ChannelRepository extends JpaRepository<Channel, UUID> {
    @EntityGraph(value = "channelWithMembers", type = EntityGraph.EntityGraphType.LOAD)
    Optional<Channel> findWithMembersById(UUID id);

    Page<Channel> findAllByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String q1,
            String q2,
            Pageable pageable
    );

    Page<Channel> findAll(Pageable pageable);
}