package com.st2i.departmentmicroservice.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class JwtUtils {

    // Keycloak default roles to ignore when extracting business roles
    private static final List<String> KEYCLOAK_DEFAULT_ROLES = List.of(
            "default-roles-pfe-realm",
            "offline_access",
            "uma_authorization"
    );

    // Get the full JWT token
    public static Jwt getJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        return null;
    }

    // Get username
    public static String getUsername() {
        Jwt jwt = getJwt();
        if (jwt != null) {
            return jwt.getClaim("preferred_username");
        }
        return null;
    }

    // Get all roles from realm_access.roles
    public static List<String> getRoles() {
        Jwt jwt = getJwt();
        if (jwt != null) {
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess != null && realmAccess.containsKey("roles")) {
                return (List<String>) realmAccess.get("roles");
            }
        }
        return Collections.emptyList();
    }

    // Check if user has a specific role
    public static boolean hasRole(String role) {
        return getRoles().contains(role);
    }

    // Get primary business role — filters out Keycloak default roles
    // used to look up RoleMetadata and get level
    public static String getPrimaryRole() {
        return getRoles().stream()
                .filter(r -> !KEYCLOAK_DEFAULT_ROLES.contains(r))
                .findFirst()
                .orElse(null);
    }

    // Get user ID (sub claim) — useful for identifying current user
    public static String getUserId() {
        Jwt jwt = getJwt();
        if (jwt != null) {
            return jwt.getClaim("sub");
        }
        return null;
    }
}