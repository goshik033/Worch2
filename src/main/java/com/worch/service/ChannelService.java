package com.worch.service;

import com.worch.exceptions.BadRequestException;
import com.worch.exceptions.ChannelNotFoundException;
import com.worch.exceptions.UserNotFoundException;
import com.worch.model.dto.request.channel.CreateChannelRequest;
import com.worch.model.dto.request.channel.UpdateChannelPasswordRequest;
import com.worch.model.dto.request.channel.UpdateChannelPrivacyRequest;
import com.worch.model.dto.request.channel.UpdateChannelRequest;
import com.worch.model.entity.Channel;
import com.worch.model.entity.User;
import com.worch.repository.ChannelRepository;
import com.worch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelService {

    private final PasswordEncoder passwordEncoder;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;

    @Transactional
    public Channel create(String login, CreateChannelRequest request) {
        User owner = userRepository.findByLogin(login)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с login " + login + " не найден"));
        boolean isPrivate = request.isPrivate();
        if (isPrivate && (request.password() == null || request.password().isBlank())) {
            log.warn("Попытка создать приватный канал без пароля, login={}", login);
            throw new BadRequestException("Для приватного канала пароль обязателен");
        }
        Channel channel = Channel.builder()
                .name(request.name())
                .description(request.description())
                .owner(owner)
                .isPrivate(isPrivate)
                .ageRestricted(request.ageRestricted())
                .build();

        if (isPrivate) {
            channel.setPassword(passwordEncoder.encode(request.password()));
        }

        return channelRepository.save(channel);
    }

    @Transactional(readOnly = true)
    public Channel getById(UUID id) {
        return channelRepository.findById(id)
                .orElseThrow(() -> new ChannelNotFoundException("Канал с id " + id + " не найден"));
    }

    @Transactional(readOnly = true)
    public Channel getWithMembersById(UUID id) {
        return channelRepository.findWithMembersById(id)
                .orElseThrow(() -> new ChannelNotFoundException("Канал с id " + id + " не найден"));
    }

    @Transactional
    public void delete(UUID id) {
        Channel channel = getById(id);
        channelRepository.delete(channel);
        log.info("Удалён канал id={}", id);
    }

    @Transactional
    public Channel update(UUID id, UpdateChannelRequest request) {
        Channel channel = getById(id);

        if (request.description() != null && !request.description().isBlank()) {
            channel.setDescription(request.description());
        }

        if (request.name() != null && !request.name().isBlank()) {
            channel.setName(request.name());
        }

        channel.setAgeRestricted(request.ageRestricted());

        log.debug("Обновление канала id={}", id);
        return channelRepository.save(channel);
    }

    @Transactional
    public Channel updatePrivacy(UUID id, UpdateChannelPrivacyRequest request) {
        Channel channel = getById(id);

        boolean isPrivate = request.isPrivate();

        if (isPrivate && (request.password() == null || request.password().isBlank())) {
            log.warn("Попытка сделать канал приватным без пароля, channelId={}", id);
            throw new BadRequestException("Для приватного канала пароль обязателен");
        }

        channel.setPrivate(isPrivate);

        if (isPrivate) {
            channel.setPassword(passwordEncoder.encode(request.password()));
        } else {
            channel.setPassword(null);
        }
        log.info("Изменена приватность канала id={}, isPrivate={}", id, isPrivate);
        return channelRepository.save(channel);
    }

    @Transactional
    public Channel updatePassword(UUID id, UpdateChannelPasswordRequest request) {
        Channel channel = getById(id);

        if (!channel.isPrivate()) {
            throw new BadRequestException("Для неприватного канала нельзя установить пароль");
        }

        channel.setPassword(passwordEncoder.encode(request.password()));

        return channelRepository.save(channel);
    }

    @Transactional(readOnly = true)
    public Page<Channel> getAll(Pageable pageable) {
        return channelRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Channel> search(String q, Pageable pageable) {
        return channelRepository.findAllByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                q,
                q,
                pageable
        );
    }
}

