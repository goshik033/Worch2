package com.worch.service;

import com.worch.exceptions.BadRequestException;
import com.worch.exceptions.ChoiceOptionNotFoundException;
import com.worch.model.dto.request.choice.CreateChoiceOptionRequest;
import com.worch.model.dto.request.choice.UpdateChoiceOptionRequest;
import com.worch.model.entity.Choice;
import com.worch.model.entity.ChoiceOption;
import com.worch.repository.ChoiceOptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChoiceOptionService {

    private final ChoiceService choiceService;
    private final ChoiceOptionRepository choiceOptionRepository;

    @Transactional
    public ChoiceOption create(UUID choiceId, CreateChoiceOptionRequest request) {
        Choice choice = choiceService.getById(choiceId);

        if (choiceOptionRepository.existsByChoiceIdAndPosition(choiceId, request.position())) {
            log.warn("Попытка создать option с занятой позицией, choiceId={}, position={}",
                    choiceId, request.position());
            throw new BadRequestException("Вариант с такой позицией уже существует");
        }

        ChoiceOption option = ChoiceOption.builder()
                .choice(choice)
                .text(request.text())
                .position(request.position())
                .build();

        ChoiceOption savedOption = choiceOptionRepository.save(option);
        log.info("Создан вариант ответа id={}, choiceId={}, position={}",
                savedOption.getId(), choiceId, savedOption.getPosition());

        return savedOption;
    }

    @Transactional(readOnly = true)
    public List<ChoiceOption> getAllByChoiceId(UUID choiceId) {
        choiceService.getById(choiceId);
        return choiceOptionRepository.findAllByChoiceIdOrderByPositionAsc(choiceId);
    }

    @Transactional(readOnly = true)
    public ChoiceOption getById(UUID choiceId, UUID optionId) {
        choiceService.getById(choiceId);

        return choiceOptionRepository.findByIdAndChoiceId(optionId, choiceId)
                .orElseThrow(() -> new ChoiceOptionNotFoundException(
                        "Вариант ответа с id " + optionId + " не найден"
                ));
    }

    @Transactional
    public ChoiceOption update(UUID choiceId, UUID optionId, UpdateChoiceOptionRequest request) {
        ChoiceOption option = getById(choiceId, optionId);

        if (request.position() != null
                && request.position() != option.getPosition()
                && choiceOptionRepository.existsByChoiceIdAndPosition(choiceId, request.position())) {
            log.warn("Попытка обновить option на занятую позицию, choiceId={}, optionId={}, position={}",
                    choiceId, optionId, request.position());
            throw new BadRequestException("Вариант с такой позицией уже существует");
        }

        if (request.text() != null && !request.text().isBlank()) {
            option.setText(request.text());
        }

        if (request.position() != null) {
            option.setPosition(request.position());
        }

        log.info("Обновлён вариант ответа id={}, choiceId={}", optionId, choiceId);
        return option;
    }

    @Transactional
    public void delete(UUID choiceId, UUID optionId) {
        ChoiceOption option = getById(choiceId, optionId);
        choiceOptionRepository.delete(option);
        log.info("Удалён вариант ответа id={}, choiceId={}", optionId, choiceId);
    }
}