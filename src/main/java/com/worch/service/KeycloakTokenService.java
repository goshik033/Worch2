package com.worch.service;

import com.worch.config.OAuth2Properties;
import lombok.RequiredArgsConstructor;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.AccessTokenResponse;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KeycloakTokenService {

    private final OAuth2Properties oAuth2Properties;

    public AccessTokenResponse getTokenByUserCredentials(String login, String password) {
        return KeycloakBuilder.builder()
                .serverUrl(oAuth2Properties.getAuthServerUrl())
                .realm(oAuth2Properties.getRealm())
                .clientId(oAuth2Properties.getClientId())
                .clientSecret(oAuth2Properties.getClientSecret())
                .username(login)
                .password(password)
                .build()
                .tokenManager()
                .getAccessToken();
    }
}
