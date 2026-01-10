package com.sumit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {


    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(requests -> requests
                    .requestMatchers("/mysecureapi").authenticated()
                    .anyRequest().permitAll())
            .formLogin(Customizer.withDefaults())
            .oauth2Login(Customizer.withDefaults());
        return http.build();
    }


    /*
    To integrate social logins in project : Register clients in ClientRegistrationRepository and provide the clientId and clientSecret
    Option-1: using below Java code
    Option-2: just provide properties in application.properties file

    @Bean
    ClientRegistrationRepository clientRegistrationRepository() {
        ClientRegistration google = googleClientRegistration();
        ClientRegistration facebook = facebookClientRegistration();
        ClientRegistration github = githubClientRegistration();
        return new InMemoryClientRegistrationRepository(google, facebook, github);
    }

    private ClientRegistration googleClientRegistration() {
        return CommonOAuth2Provider.GOOGLE.getBuilder("google").clientId("<GOOGLE_CLIENT_ID>")
                .clientSecret("<GOOGLE_CLIENT_SECRET>").build();
    }

    private ClientRegistration facebookClientRegistration() {
        return CommonOAuth2Provider.FACEBOOK.getBuilder("facebook").clientId("<FACEBOOK_CLIENT_ID>")
                .clientSecret("FACEBOOK_CLIENT_SECRET").build();
    }

    private ClientRegistration githubClientRegistration() {
        return CommonOAuth2Provider.GITHUB.getBuilder("github").clientId("Iv23li4x5ROjiIzhADXE")
                .clientSecret("ab5f8d0e316c8e51f75c73b074d4b9b68c05e4c0").build();
    }*/


}