package com.worch.controllers;


import com.worch.mapper.ChannelMapper;
import com.worch.model.dto.request.channel.CreateChannelRequest;
import com.worch.model.dto.request.channel.UpdateChannelPasswordRequest;
import com.worch.model.dto.request.channel.UpdateChannelPrivacyRequest;
import com.worch.model.dto.request.channel.UpdateChannelRequest;
import com.worch.model.dto.response.ChannelResponseDto;
import com.worch.model.entity.Channel;
import com.worch.service.ChannelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/channels")
@RequiredArgsConstructor
public class ChannelController {
    private final ChannelService channelService;
    private final ChannelMapper channelMapper;

    @GetMapping("/{id}")
    public ResponseEntity<ChannelResponseDto> getChannelById(@PathVariable UUID id) {

        Channel channel = channelService.getById(id);
        return ResponseEntity.ok(channelMapper.toDto(channel));
    }

    @PostMapping
    public ResponseEntity<ChannelResponseDto> createChannel(@Valid @RequestBody CreateChannelRequest request,
                                                                   Authentication authentication) {
        Channel channel = channelService.create(authentication.getName(), request);
        ChannelResponseDto response = channelMapper.toDto(channel);

        URI location = URI.create("/api/v1/channels/" + channel.getId());

        return ResponseEntity.created(location).body(response);
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("@channelSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<Void> deleteChannelById(@PathVariable UUID id) {
        channelService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("@channelSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChannelResponseDto> updateChannel(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateChannelRequest request
    ) {
        Channel channel = channelService.update(id, request);
        ChannelResponseDto response = channelMapper.toDto(channel);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/privacy")
    @PreAuthorize("@channelSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChannelResponseDto> updateChannelPrivacy(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateChannelPrivacyRequest request
    ) {
        Channel channel = channelService.updatePrivacy(id, request);
        ChannelResponseDto response = channelMapper.toDto(channel);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/password")
    @PreAuthorize("@channelSecurity.canEdit(#id, authentication.name)")
    public ResponseEntity<ChannelResponseDto> updateChannelPassword(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateChannelPasswordRequest request
    ) {
        Channel channel = channelService.updatePassword(id, request);
        ChannelResponseDto response = channelMapper.toDto(channel);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<ChannelResponseDto> getChannelWithMembersById(@PathVariable UUID id) {
        Channel channel = channelService.getWithMembersById(id);
        return ResponseEntity.ok(channelMapper.toDto(channel));
    }

    @GetMapping
    public ResponseEntity<Page<ChannelResponseDto>> getAllChannels(Pageable pageable) {
        Page<ChannelResponseDto> response = channelService.getAll(pageable)
                .map(channelMapper::toDto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ChannelResponseDto>> searchChannels(
            @RequestParam String query,
            Pageable pageable
    ) {
        Page<ChannelResponseDto> response = channelService.search(query, pageable)
                .map(channelMapper::toDto);
        return ResponseEntity.ok(response);
    }
}
