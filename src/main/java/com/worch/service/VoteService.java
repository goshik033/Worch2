package com.worch.service;

import com.worch.exceptions.BadRequestException;
import com.worch.exceptions.VoteNotFoundException;
import com.worch.model.dto.request.CreateVoteRequest;
import com.worch.model.entity.Choice;
import com.worch.model.entity.ChoiceOption;
import com.worch.model.entity.User;
import com.worch.model.entity.Vote;
import com.worch.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final ChoiceService choiceService;
    private final ChoiceOptionService choiceOptionService;
    private final UserService userService;

    @Transactional
    public Vote create(UUID choiceId, CreateVoteRequest request, String login) {
        User user = userService.getByLogin(login);
        Choice choice = choiceService.getById(choiceId);
        ChoiceOption option = choiceOptionService.getById(choiceId, request.optionId());

        if (voteRepository.existsByChoiceIdAndUserId(choiceId, user.getId())) {
            log.warn("Повторная попытка голосования, choiceId={}, userId={}", choiceId, user.getId());
            throw new BadRequestException("Пользователь уже проголосовал за этот choice");
        }

        Vote vote = Vote.builder()
                .choice(choice)
                .option(option)
                .user(user)
                .build();

        Vote savedVote = voteRepository.save(vote);
        log.info("Создан vote id={}, choiceId={}, optionId={}, userId={}",
                savedVote.getId(), choiceId, option.getId(), user.getId());

        return savedVote;
    }

    @Transactional(readOnly = true)
    public Vote getMyVote(UUID choiceId, String login) {
        User user = userService.getByLogin(login);

        return voteRepository.findByChoiceIdAndUserId(choiceId, user.getId())
                .orElseThrow(() -> new VoteNotFoundException("Голос пользователя для choice не найден"));
    }

    @Transactional(readOnly = true)
    public List<Vote> getAllByChoice(UUID choiceId) {
        choiceService.getById(choiceId);
        return voteRepository.findAllByChoiceId(choiceId);
    }

    @Transactional
    public void deleteMyVote(UUID choiceId, String login) {
        User user = userService.getByLogin(login);

        Vote vote = voteRepository.findByChoiceIdAndUserId(choiceId, user.getId())
                .orElseThrow(() -> new VoteNotFoundException("Голос пользователя для choice не найден"));

        voteRepository.delete(vote);
        log.info("Удалён vote id={}, choiceId={}, userId={}", vote.getId(), choiceId, user.getId());
    }
}