package com.worch.controllers;

import com.worch.model.dto.request.CreateVoteRequest;
import com.worch.model.dto.response.ErrorResponse;
import com.worch.model.dto.response.VoteResponse;
import com.worch.model.entity.Vote;
import com.worch.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/choices")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    @Operation(
            summary = "Проголосовать за option",
            description = "Создаёт голос текущего пользователя для указанного choice",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Голос успешно создан",
                    content = @Content(schema = @Schema(implementation = VoteResponse.class))),
            @ApiResponse(responseCode = "400", description = "Пользователь уже проголосовал или переданы некорректные данные",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Choice, option или пользователь не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PostMapping("/{id}/votes")
    public ResponseEntity<VoteResponse> createVote(@PathVariable UUID id,
                                                   @RequestBody @Valid CreateVoteRequest request,
                                                   Authentication authentication) {
        Vote vote = voteService.create(id, request, authentication.getName());

        VoteResponse response = new VoteResponse(
                vote.getId(),
                vote.getChoice().getId(),
                vote.getOption().getId(),
                vote.getUser().getId(),
                vote.getVotedAt()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Получить мой голос",
            description = "Возвращает голос текущего пользователя для указанного choice",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Голос успешно получен",
                    content = @Content(schema = @Schema(implementation = VoteResponse.class))),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Голос, choice или пользователь не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/{id}/votes/me")
    public ResponseEntity<VoteResponse> getMyVote(@PathVariable UUID id,
                                                  Authentication authentication) {
        Vote vote = voteService.getMyVote(id, authentication.getName());

        VoteResponse response = new VoteResponse(
                vote.getId(),
                vote.getChoice().getId(),
                vote.getOption().getId(),
                vote.getUser().getId(),
                vote.getVotedAt()
        );

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Получить все голоса по choice",
            description = "Возвращает список всех голосов для указанного choice"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список голосов успешно получен",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = VoteResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Choice не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @GetMapping("/{id}/votes")
    public ResponseEntity<List<VoteResponse>> getAllVotes(@PathVariable UUID id) {
        List<VoteResponse> response = voteService.getAllByChoice(id)
                .stream()
                .map(vote -> new VoteResponse(
                        vote.getId(),
                        vote.getChoice().getId(),
                        vote.getOption().getId(),
                        vote.getUser().getId(),
                        vote.getVotedAt()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }
    @Operation(
            summary = "Удалить мой голос",
            description = "Удаляет голос текущего пользователя для указанного choice",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Голос успешно удалён"),
            @ApiResponse(responseCode = "401", description = "Требуется аутентификация",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Голос, choice или пользователь не найдены",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}/votes/me")
    public ResponseEntity<Void> deleteMyVote(@PathVariable UUID id,
                                             Authentication authentication) {
        voteService.deleteMyVote(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}