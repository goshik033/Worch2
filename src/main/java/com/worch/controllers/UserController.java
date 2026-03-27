package com.worch.controllers;

import com.worch.mapper.UserMapper;
import com.worch.model.dto.request.user.UpdateUserPasswordRequest;
import com.worch.model.dto.request.user.UpdateUserRequest;
import com.worch.model.dto.response.UserResponseDto;
import com.worch.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor

public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getCurrentUser(Authentication authentication) {

        UserResponseDto user = userMapper.toDto(userService.getByLogin(authentication.getName()));
        return ResponseEntity.ok(user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable UUID id) {

        UserResponseDto user = userMapper.toDto(userService.getById(id));
        return ResponseEntity.ok(user);
    }
    @GetMapping("/search")
    public ResponseEntity<Page<UserResponseDto>> searchUsers(@RequestParam String q, Pageable pageable) {

        Page<UserResponseDto> users = userService.search(q,  pageable).map(userMapper::toDto);
        return ResponseEntity.ok(users);
    }
    @GetMapping
    public ResponseEntity<Page<UserResponseDto>> getAll( Pageable pageable) {

        Page<UserResponseDto> users = userService.getAll( pageable).map(userMapper::toDto);
        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void>  deleteUser(Authentication authentication) {

        userService.delete(authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponseDto> updateCurrentUser(
            Authentication authentication,
            @RequestBody @Valid UpdateUserRequest request) {

        UserResponseDto user = userMapper.toDto(userService.update(authentication.getName(), request));
        return ResponseEntity.ok(user);
    }
    @PatchMapping("/me/password")
    public ResponseEntity<UserResponseDto> updateCurrentUserPassword(
            Authentication authentication,
            @RequestBody @Valid UpdateUserPasswordRequest request) {

        UserResponseDto user = userMapper.toDto(userService.updatePassword(authentication.getName(), request));
        return ResponseEntity.ok(user);
    }
}
