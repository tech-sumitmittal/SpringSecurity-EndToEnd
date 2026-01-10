package com.sumit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {

        // provide keycloak role convertor to Jwt Authentication convertor bean
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());

        http
             // make it stateless (No server-side sessions. Perfect for API-to-API auth)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // disable csrf
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(requests -> requests
                    .requestMatchers("/sindetails").hasRole("USER")
                    .requestMatchers("/contactdetails").permitAll()
                    .anyRequest().authenticated())


            //.formLogin(Customizer.withDefaults())     HTML Form    : Enables username/password login using an HTML form (session is created)
            //.httpBasic(Customizer.withDefaults())     APIs         : Enables HTTP Basic authentication (username:password in every request, no session created)
            //.oauth2Login(Customizer.withDefaults())   Social Login : Enables OAuth2 login for social logins

            // Keycloak: Validates JWT access tokens issued by Keycloak and enforces authorization rules
            .oauth2ResourceServer(rsc -> rsc.jwt(jwtConfigurer ->
                jwtConfigurer.jwtAuthenticationConverter(jwtAuthenticationConverter)));

        return http.build();
    }


}