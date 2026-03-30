package com.worch.config;

import com.worch.repository.GroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GroupSecurity {

    private final GroupRepository groupRepository;

    public boolean canAccess(UUID groupId, String login) {
        return groupRepository.findById(groupId)
                .map(group -> group.getOwner().getLogin().equals(login))
                .orElse(false);
    }
}
