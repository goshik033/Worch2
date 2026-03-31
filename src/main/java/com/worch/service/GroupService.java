package com.worch.service;

import com.worch.exceptions.GroupNotFoundException;
import com.worch.model.dto.request.CreateGroupRequest;
import com.worch.model.dto.request.UpdateGroupRequest;
import com.worch.model.entity.Group;
import com.worch.model.entity.User;
import com.worch.repository.GroupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public Group getById(UUID id, String login) {
        User owner = userService.getByLogin(login);

        return groupRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new GroupNotFoundException("Группа с id " + id + " не найдена"));
    }

    @Transactional
    public Group create(CreateGroupRequest request, String login) {
        User owner = userService.getByLogin(login);

        Group parent = null;
        if (request.parentId() != null) {
            parent = groupRepository.findByIdAndOwnerId(request.parentId(), owner.getId())
                    .orElseThrow(() -> new GroupNotFoundException(
                            "Родительская группа с id " + request.parentId() + " не найдена"
                    ));
        }

        Group group = Group.builder()
                .name(request.name())
                .owner(owner)
                .parent(parent)
                .build();

        Group savedGroup = groupRepository.save(group);
        log.info("Создана группа id={}, ownerLogin={}", savedGroup.getId(), login);

        return savedGroup;
    }

    @Transactional
    public Group update(UUID id, UpdateGroupRequest request, String login) {
        User owner = userService.getByLogin(login);

        Group group = groupRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new GroupNotFoundException("Группа с id " + id + " не найдена"));

        if (hasText(request.name())) {
            group.setName(request.name());
        }

        Group updatedGroup = groupRepository.save(group);
        log.info("Обновлена группа id={}, ownerLogin={}", id, login);

        return updatedGroup;
    }

    @Transactional
    public void delete(UUID id, String login) {
        User owner = userService.getByLogin(login);

        Group group = groupRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new GroupNotFoundException("Группа с id " + id + " не найдена"));

        groupRepository.delete(group);
        log.info("Удалена группа id={}, ownerLogin={}", id, login);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
