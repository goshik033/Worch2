package com.worch.service;

import com.worch.config.OAuth2Properties;
import com.worch.exceptions.KeycloakOperationException;
import com.worch.model.dto.request.RegisterRequest;
import com.worch.model.dto.request.user.UpdateUserRequest;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakService {

    @Value("${keycloak.default-role:user}")
    private String defaultRole;

    private final Keycloak keycloakAdmin;
    private final OAuth2Properties oAuth2Properties;


    public String createUser(RegisterRequest request) {
        UserRepresentation userRep = buildUserRepresentation(request);
        String userId = createUserInKeycloak(userRep);
        assignDefaultRole(userId);
        return userId;
    }

    public void updatePasswordById(String keycloakUserId, String newPassword) {
        try {
            log.debug("Обновление пароля пользователя в Keycloak, userId={}", keycloakUserId);

            getRealmResource()
                    .users()
                    .get(keycloakUserId)
                    .resetPassword(createPasswordCredential(newPassword));
        } catch (Exception e) {
            log.error("Ошибка обновления пароля в Keycloak, userId={}: {}", keycloakUserId, e.getMessage(), e);
            throw new KeycloakOperationException(
                    "Ошибка обновления пароля в Keycloak: " + e.getMessage(),
                    500
            );
        }
    }

    public void updateUserById(String keycloakUserId, UpdateUserRequest request) {
        try {
            var userResource = getRealmResource().users().get(keycloakUserId);
            UserRepresentation userRep = userResource.toRepresentation();

            if (hasText(request.email())) {
                userRep.setEmail(request.email());
            }
            if (hasText(request.firstName())) {
                userRep.setFirstName(request.firstName());
            }
            if (hasText(request.lastName())) {
                userRep.setLastName(request.lastName());
            }
            log.debug("Обновление пользователя в Keycloak, userId={}, email={}, firstName={}, lastName={}",
                    keycloakUserId, userRep.getEmail(), userRep.getFirstName(), userRep.getLastName());
            userResource.update(userRep);
        } catch (Exception e) {
            log.error("Ошибка обновления пользователя в Keycloak, userId={}: {}", keycloakUserId, e.getMessage(), e);
            throw new KeycloakOperationException(
                    "Ошибка обновления пользователя в Keycloak: " + e.getMessage(),
                    500
            );
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public void rollbackUserCreationById(String userId) {
        try {
            log.warn("Откат создания пользователя в Keycloak, userId={}", userId);
            getRealmResource().users().delete(userId);
        } catch (Exception e) {
            log.error("Не удалось откатить создание пользователя, userId={}: {}", userId, e.getMessage(), e);
            throw new KeycloakOperationException(
                    "Не удалось откатить создание пользователя: " + e.getMessage(),
                    500
            );
        }
    }

    private UserRepresentation buildUserRepresentation(RegisterRequest request) {
        UserRepresentation user = new UserRepresentation();
        user.setUsername(request.login());
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEnabled(true);
        user.setCredentials(Collections.singletonList(createPasswordCredential(request.password())));
        return user;
    }

    private CredentialRepresentation createPasswordCredential(String password) {
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);
        return credential;
    }

    private String createUserInKeycloak(UserRepresentation user) {
        try (Response response = getRealmResource().users().create(user)) {
            validateResponse(response);
            return extractUserId(response);
        } catch (KeycloakOperationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при создании пользователя в Keycloak: {}", e.getMessage(), e);
            throw new KeycloakOperationException(
                    "Ошибка при создании пользователя в Keycloak: " + e.getMessage(),
                    500
            );
        }
    }

    private void assignDefaultRole(String userId) {
        try {
            RoleRepresentation role = getRoleRepresentation();
            getRealmResource().users().get(userId).roles().realmLevel().add(Collections.singletonList(role));
        } catch (Exception e) {
            log.error("Ошибка назначения роли пользователю, userId={}: {}", userId, e.getMessage(), e);
            throw new KeycloakOperationException("Ошибка назначения роли пользователю: " + e.getMessage(), 500);
        }
    }

    private RoleRepresentation getRoleRepresentation() {
        RoleRepresentation role = getRealmResource().roles().get(defaultRole).toRepresentation();
        if (role == null) {
            throw new KeycloakOperationException("Роль не найдена: " + defaultRole, 404);
        }
        return role;
    }

    private void validateResponse(Response response) {
        if (response.getStatus() != Response.Status.CREATED.getStatusCode()) {
            String error = response.readEntity(String.class);
            log.warn("Keycloak вернул неуспешный response: status={}, body={}", response.getStatus(), error);
            throw new KeycloakOperationException("Ошибка Keycloak API: " + error, response.getStatus());
        }
    }

    private String extractUserId(Response response) {
        String location = response.getHeaderString("Location");
        if (location == null || !location.contains("/users/")) {
            throw new KeycloakOperationException("Некорректный ответ Keycloak, не удалось получить userId", 500);
        }
        return location.substring(location.lastIndexOf('/') + 1);
    }

    private RealmResource getRealmResource() {
        return keycloakAdmin.realm(oAuth2Properties.getRealm());
    }
}
