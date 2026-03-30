package com.worch.repository;

import com.worch.model.entity.GroupUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GroupUserRepository extends JpaRepository<GroupUser, UUID> {

    boolean existsByGroupIdAndUserId(UUID groupId, UUID userId);

    Optional<GroupUser> findByGroupIdAndUserId(UUID groupId, UUID userId);

    List<GroupUser> findAllByGroupId(UUID groupId);
}