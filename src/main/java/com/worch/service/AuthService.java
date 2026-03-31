package com.worch.service;

import com.worch.exceptions.*;
import com.worch.model.dto.request.LoginRequest;
import com.worch.model.dto.request.RegisterRequest;
import com.worch.model.dto.request.user.UpdateUserPasswordRequest;
import com.worch.model.dto.request.user.UpdateUserRequest;
import com.worch.model.dto.response.LoginResponse;
import com.worch.model.entity.User;
import com.worch.repository.UserRepository;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.ProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.representations.AccessTokenResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final KeycloakService keycloakService;
    private final UserRepository userRepository;
    private final KeycloakTokenService keycloakTokenService;

    @Transactional
    public User register(RegisterRequest request) {
        validateUniqueFields(request);

        String keycloakUserId = keycloakService.createUser(request);

        User user = User.builder()
                .phone(request.phone())
                .login(request.login())
                .email(request.email())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .keycloakUserId(keycloakUserId)
                .build();

        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            log.error("Ошибка сохранения пользователя в БД после создания в Keycloak, login={}", request.login(), e);
            keycloakService.rollbackUserCreationById(keycloakUserId);
            throw new DatabaseOperationException("Нарушено ограничение целостности данных", e);
        } catch (Exception e) {
            log.error("Неожиданная ошибка сохранения пользователя, login={}", request.login(), e);
            keycloakService.rollbackUserCreationById(keycloakUserId);
            throw new DatabaseOperationException("Ошибка сохранения пользователя", e);
        }
    }

    @Transactional
    public void updatePassword(String login, UpdateUserPasswordRequest request) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        keycloakService.updatePasswordById(user.getKeycloakUserId(), request.password());
    }

    public LoginResponse login(LoginRequest request) {
        try {
            AccessTokenResponse tokenResponse = keycloakTokenService.getTokenByUserCredentials(request.login(), request.password());

            return new LoginResponse(
                    tokenResponse.getToken(),
                    tokenResponse.getRefreshToken()
            );
        } catch (NotAuthorizedException e) {
            log.warn("Неуспешная попытка входа, login={}", request.login());
            throw new InvalidPasswordException("Неверные учетные данные");
        } catch (ProcessingException e) {
            log.error("Keycloak недоступен при попытке входа, login={}", request.login(), e);
            throw new KeycloakOperationException("Keycloak недоступен или произошла ошибка сети", 503);
        } catch (Exception e) {
            log.error("Ошибка авторизации через Keycloak, login={}", request.login(), e);
            throw new KeycloakOperationException("Ошибка авторизации через Keycloak", 500);
        }
    }

    @Transactional
    public User updateCurrentUser(String currentLogin, UpdateUserRequest request) {
        User user = userRepository.findByLogin(currentLogin)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        validateUniqueFieldsForUpdate(user, request);

        keycloakService.updateUserById(user.getKeycloakUserId(), request);

        if (hasText(request.phone())) {
            user.setPhone(request.phone());
        }
        if (hasText(request.email())) {
            user.setEmail(request.email());
        }

        if (hasText(request.firstName())) {
            user.setFirstName(request.firstName());
        }
        if (hasText(request.lastName())) {
            user.setLastName(request.lastName());
        }

        return user;
    }

    private void validateUniqueFieldsForUpdate(User user, UpdateUserRequest request) {

        if (hasText(request.email()) && !request.email().equals(user.getEmail())
                && userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Почта уже занята");
        }

        if (hasText(request.phone()) && !request.phone().equals(user.getPhone())
                && userRepository.existsByPhone(request.phone())) {
            throw new PhoneAlreadyExistsException("Телефон уже занят");
        }
    }

    private void validateUniqueFields(RegisterRequest request) {
        if (userRepository.existsByLogin(request.login())) {
            throw new LoginAlreadyExistsException("Логин уже занят");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Почта уже занята");
        }
        if (userRepository.existsByPhone(request.phone())) {
            throw new PhoneAlreadyExistsException("Телефон уже занят");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
