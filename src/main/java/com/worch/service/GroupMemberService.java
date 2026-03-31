package com.worch.service;

import com.worch.exceptions.BadRequestException;
import com.worch.exceptions.GroupNotFoundException;
import com.worch.model.dto.request.AddUserToGroupRequest;
import com.worch.model.entity.Group;
import com.worch.model.entity.GroupUser;
import com.worch.model.entity.User;
import com.worch.repository.GroupRepository;
import com.worch.repository.GroupUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupMemberService {

    private final GroupRepository groupRepository;
    private final GroupUserRepository groupUserRepository;
    private final UserService userService;

    @Transactional
    public User addUserToGroup(UUID groupId, AddUserToGroupRequest request, String login) {
        User owner = userService.getByLogin(login);

        Group group = groupRepository.findByIdAndOwnerId(groupId, owner.getId())
                .orElseThrow(() -> new GroupNotFoundException("Группа с id " + groupId + " не найдена"));

        User userToAdd = userService.getById(request.userId());

        if (groupUserRepository.existsByGroupIdAndUserId(group.getId(), userToAdd.getId())) {
            log.warn("Попытка повторно добавить пользователя в группу, groupId={}, userId={}, ownerLogin={}",
                    groupId, userToAdd.getId(), login);
            throw new BadRequestException("Пользователь уже состоит в группе");
        }

        GroupUser groupUser = GroupUser.builder()
                .group(group)
                .user(userToAdd)
                .build();

        groupUserRepository.save(groupUser);
        log.info("Пользователь добавлен в группу, groupId={}, userId={}, ownerLogin={}",
                groupId, userToAdd.getId(), login);
        return userToAdd;
    }

    @Transactional
    public void removeUserFromGroup(UUID groupId, UUID userId, String login) {
        User owner = userService.getByLogin(login);

        Group group = groupRepository.findByIdAndOwnerId(groupId, owner.getId())
                .orElseThrow(() -> new GroupNotFoundException("Группа с id " + groupId + " не найдена"));

        GroupUser groupUser = groupUserRepository.findByGroupIdAndUserId(group.getId(), userId)
                .orElseThrow(() -> new BadRequestException("Пользователь не состоит в группе"));

        groupUserRepository.delete(groupUser);
        log.info("Пользователь удалён из группы, groupId={}, userId={}, ownerLogin={}",
                groupId, userId, login);
    }

    @Transactional(readOnly = true)
    public List<GroupUser> getMembers(UUID groupId, String login) {
        User owner = userService.getByLogin(login);

        Group group = groupRepository.findByIdAndOwnerId(groupId, owner.getId())
                .orElseThrow(() -> new GroupNotFoundException("Группа с id " + groupId + " не найдена"));

        return groupUserRepository.findAllByGroupId(group.getId());
    }
}