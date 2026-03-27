package com.worch.service;

import com.worch.exceptions.BadRequestException;
import com.worch.exceptions.UserNotFoundException;
import com.worch.model.dto.request.user.UpdateUserPasswordRequest;
import com.worch.model.dto.request.user.UpdateUserRequest;
import com.worch.model.entity.User;
import com.worch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с id " + id + " не найден"));
    }

    @Transactional(readOnly = true)
    public User getByLogin(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с login " + login + " не найден"));
    }

    @Transactional
    public User updatePassword(String login, UpdateUserPasswordRequest request) {
        User user = getByLogin(login);
        user.setPassword(passwordEncoder.encode(request.password()));
        return userRepository.save(user);
    }

    @Transactional
    public void delete(String login) {
        User user = getByLogin(login);
        userRepository.delete(user);
    }

    @Transactional
    public User update(String login, UpdateUserRequest request) {
        User user = getByLogin(login);

        if (hasText(request.phone()) && !request.phone().equals(user.getPhone())) {
            if (userRepository.existsByPhone(request.phone())) {
                throw new BadRequestException("Пользователь с phone " + request.phone() + " уже существует");
            }
            user.setPhone(request.phone());
        }

        if (hasText(request.email()) && !request.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.email())) {
                throw new BadRequestException("Пользователь с email " + request.email() + " уже существует");
            }
            user.setEmail(request.email());
        }

        if (hasText(request.login()) && !request.login().equals(user.getLogin())) {
            if (userRepository.existsByLogin(request.login())) {
                throw new BadRequestException("Пользователь с login " + request.login() + " уже существует");
            }
            user.setLogin(request.login());
        }

        if (hasText(request.firstName())) {
            user.setFirstName(request.firstName());
        }

        if (hasText(request.lastName())) {
            user.setLastName(request.lastName());
        }

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Page<User> getAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<User> search(String query, Pageable pageable) {
        if (!hasText(query)) {
            return userRepository.findAll(pageable);
        }
        return userRepository.
                findAllByLoginContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        query, query, query, pageable);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
