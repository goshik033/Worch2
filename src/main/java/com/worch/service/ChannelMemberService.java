package com.worch.service;

import com.worch.exceptions.BadRequestException;
import com.worch.exceptions.ChannelNotFoundException;
import com.worch.exceptions.UserNotFoundException;
import com.worch.model.dto.request.channel.AddUserToChannelRequest;
import com.worch.model.dto.request.channel.JoinChannelRequest;
import com.worch.model.entity.Channel;
import com.worch.model.entity.ChannelUser;
import com.worch.model.entity.Role;
import com.worch.model.entity.User;
import com.worch.repository.ChannelRepository;
import com.worch.repository.ChannelUserRepository;
import com.worch.repository.RoleRepository;
import com.worch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChannelMemberService {

    private final ChannelRepository channelRepository;
    private final ChannelUserRepository channelUserRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ChannelUser addUserToChannel(UUID channelId, AddUserToChannelRequest request) {
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new ChannelNotFoundException("Канал с id " + channelId + " не найден"));

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new UserNotFoundException("Пользователь с id " + request.userId() + " не найден"));

        Role role = roleRepository.findById(request.roleId())
                .orElseThrow(() -> new BadRequestException("Роль с id " + request.roleId() + " не найдена"));

        if (channelUserRepository.existsByChannelIdAndUserId(channelId, request.userId())) {
            throw new BadRequestException("Пользователь уже состоит в канале");
        }

        ChannelUser channelUser = ChannelUser.builder()
                .channel(channel)
                .user(user)
                .role(role)
                .build();

        return channelUserRepository.save(channelUser);
    }

    @Transactional
    public void removeUserFromChannel(UUID channelId, UUID userId) {
        ChannelUser channelUser = channelUserRepository.findByChannelIdAndUserId(channelId, userId)
                .orElseThrow(() -> new BadRequestException("Пользователь не состоит в канале"));

        channelUserRepository.delete(channelUser);
    }

    @Transactional(readOnly = true)
    public List<ChannelUser> getMembers(UUID channelId) {
        if (!channelRepository.existsById(channelId)) {
            throw new ChannelNotFoundException("Канал с id " + channelId + " не найден");
        }

        return channelUserRepository.findAllByChannelId(channelId);
    }

    @Transactional
    public ChannelUser joinPrivateChannel(UUID channelId, String login, JoinChannelRequest request) {
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new ChannelNotFoundException("Канал с id " + channelId + " не найден"));

        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с login " + login + " не найден"));

        if (!channel.isPrivate()) {
            throw new BadRequestException("Этот канал не является приватным");
        }

        if (channelUserRepository.existsByChannelIdAndUserId(channelId, user.getId())) {
            throw new BadRequestException("Пользователь уже состоит в канале");
        }

        if (channel.getPassword() == null || !passwordEncoder.matches(request.password(), channel.getPassword())) {
            throw new BadRequestException("Неверный пароль канала");
        }

        Role defaultRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new BadRequestException("Роль USER не найдена"));

        ChannelUser channelUser = ChannelUser.builder()
                .channel(channel)
                .user(user)
                .role(defaultRole)
                .build();

        return channelUserRepository.save(channelUser);
    }
}