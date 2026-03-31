package com.worch.service;

import com.worch.exceptions.BadRequestException;
import com.worch.exceptions.ChoiceNotFoundException;
import com.worch.model.dto.request.choice.ChangeChoiceStatusRequest;
import com.worch.model.dto.request.choice.CreateChoiceRequest;
import com.worch.model.dto.request.choice.UpdateChoiceRequest;
import com.worch.model.entity.Channel;
import com.worch.model.entity.Choice;
import com.worch.model.entity.User;
import com.worch.model.enums.ChoiceStatus;
import com.worch.repository.ChoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChoiceService {

    private final ChoiceRepository choiceRepository;
    private final UserService userService;
    private final ChannelService channelService;

    @Transactional(readOnly = true)
    public Choice getById(UUID id) {
        return choiceRepository.findById(id)
                .orElseThrow(() -> new ChoiceNotFoundException("Чойс с id " + id + " не найден"));
    }

    @Transactional(readOnly = true)
    public Page<Choice> getAllUserChoices(String login, Pageable pageable) {
        User creator = userService.getByLogin(login);
        return choiceRepository.findAllByCreatorId(creator.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Choice> getAll(Pageable pageable) {
        return choiceRepository.findAll(pageable);
    }

    @Transactional
    public Choice create(CreateChoiceRequest request, String login) {
        User creator = userService.getByLogin(login);

        if (request.personal() && request.channelId() != null) {
            log.warn("Попытка создать персональный чойс с channelId, login={}, channelId={}",
                    login, request.channelId());
            throw new BadRequestException("Персональный чойс не может быть привязан к каналу");
        }

        Channel channel = null;
        if (request.channelId() != null) {
            channel = channelService.getById(request.channelId());
        }

        Choice choice = Choice.builder()
                .creator(creator)
                .channel(channel)
                .title(request.title())
                .description(request.description())
                .personal(request.personal())
                .imageUrl(request.imageUrl())
                .status(ChoiceStatus.ACTIVE)
                .deadline(request.deadline())
                .build();

        Choice savedChoice = choiceRepository.save(choice);
        log.info("Создан choice id={}, creatorLogin={}, personal={}, channelId={}",
                savedChoice.getId(),
                login,
                savedChoice.isPersonal(),
                savedChoice.getChannel() != null ? savedChoice.getChannel().getId() : null);

        return savedChoice;
    }

    @Transactional
    public Choice update(UUID id, UpdateChoiceRequest request) {
        Choice choice = getById(id);

        if (request.personal() != null && request.personal() && choice.getChannel() != null) {
            log.warn("Попытка сделать чойс персональным при привязке к каналу, choiceId={}, channelId={}",
                    id, choice.getChannel().getId());
            throw new BadRequestException("Персональный чойс не может быть привязан к каналу");
        }

        if (request.personal() != null) {
            choice.setPersonal(request.personal());
        }

        if (request.description() != null && !request.description().isBlank()) {
            choice.setDescription(request.description());
        }
        if (request.title() != null && !request.title().isBlank()) {
            choice.setTitle(request.title());
        }
        if (request.imageUrl() != null && !request.imageUrl().isBlank()) {
            choice.setImageUrl(request.imageUrl());
        }
        if (request.deadline() != null) {
            choice.setDeadline(request.deadline());
        }

        log.info("Обновлён choice id={}", id);
        return choice;
    }

    @Transactional
    public Choice updateStatus(UUID id, ChangeChoiceStatusRequest request) {
        Choice choice = getById(id);
        ChoiceStatus oldStatus = choice.getStatus();
        choice.setStatus(request.status());

        log.info("Изменён статус choice id={}, oldStatus={}, newStatus={}",
                id, oldStatus, request.status());

        return choice;
    }

    @Transactional
    public void delete(UUID id) {
        Choice choice = getById(id);
        choiceRepository.delete(choice);
        log.info("Удалён choice id={}", id);
    }
}