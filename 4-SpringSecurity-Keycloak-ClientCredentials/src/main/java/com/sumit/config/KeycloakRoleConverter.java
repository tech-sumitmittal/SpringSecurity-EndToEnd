package com.sumit.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    // Access Token (extract Roles) → Granted Authorities

    // Extracts Keycloak roles from JWT token(realm_access.roles) and convert them into spring security desired format (GrantedAuthority)
    // - Reads raw JWT claims
    // - Extract realm_access.roles
    // - Convert ["ACCOUNTS", "CARDS", "LOANS"] → ["ROLE_ACCOUNTS", "ROLE_CARDS", "ROLE_LOANS"]
    // - returns Collection<GrantedAuthority>

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwtAccessToken) {
        Map<String, Object> realmRoles = (Map<String, Object>) jwtAccessToken.getClaims().get("realm_access");
        if (realmRoles == null || realmRoles.isEmpty())
            return new ArrayList<>();

        // Realm Roles -> Granted Authorities
        return ((List<String>) realmRoles
                .get("roles"))
                .stream()
                .map(roleName -> "ROLE_" + roleName)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

}