package com.worch.repository;

import com.worch.model.entity.ChoiceOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChoiceOptionRepository extends JpaRepository<ChoiceOption, UUID> {

    List<ChoiceOption> findAllByChoiceIdOrderByPositionAsc(UUID choiceId);

    Optional<ChoiceOption> findByIdAndChoiceId(UUID id, UUID choiceId);

    boolean existsByChoiceIdAndPosition(UUID choiceId, int position);
}
