package com.worch.repository;

import com.worch.model.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VoteRepository extends JpaRepository<Vote, UUID> {

    boolean existsByChoiceIdAndUserId(UUID choiceId, UUID userId);

    Optional<Vote> findByChoiceIdAndUserId(UUID choiceId, UUID userId);

    List<Vote> findAllByChoiceId(UUID choiceId);
}