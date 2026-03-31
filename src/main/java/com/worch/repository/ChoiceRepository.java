package com.worch.repository;

import com.worch.model.entity.Choice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ChoiceRepository extends JpaRepository<Choice, UUID>,
        JpaSpecificationExecutor<Choice> {
    Page<Choice> findAllByCreatorId(UUID creatorId, Pageable pageable);
}
