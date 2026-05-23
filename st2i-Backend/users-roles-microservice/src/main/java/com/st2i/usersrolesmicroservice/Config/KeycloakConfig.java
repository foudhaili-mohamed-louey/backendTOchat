package com.st2i.usersrolesmicroservice.Config;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KeycloakConfig {

    @Bean
    public Keycloak keycloakAdmin() {
        return KeycloakBuilder.builder()
                .serverUrl("http://localhost:8080") // your Keycloak server URL
                .realm("pfe-realm")
                .clientId("users-roles-admin")
                .clientSecret("ztMEnIL2iJRSChsiprVHfUnuNYf5369t")
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .build();
    }

}
