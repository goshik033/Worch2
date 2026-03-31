package com.worch.config;

import com.worch.repository.ChoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ChoiceSecurity {
    final private ChoiceRepository choiceRepository;

    public boolean canEdit(UUID id, String login) {
        return choiceRepository.findById(id)
                .map(choice -> choice.getCreator().getLogin().equals(login))
                .orElse(false);
    }

}
