package com.sumit.config;

import com.sumit.exceptionhandling.CustomAccessDeniedHandler;
import com.sumit.exceptionhandling.CustomBasicAuthenticationEntryPoint;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Collections;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtTokenValidationFilter tokenValidationFilter;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {

        http
            .sessionManagement(sessionConfig -> sessionConfig
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))            //JWT

            .cors(corsConfig -> corsConfig.configurationSource(new CorsConfigurationSource() {
                @Override
                public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
                    CorsConfiguration config = new CorsConfiguration();
                    config.setAllowedOrigins(Collections.singletonList("http://localhost:4200"));
                    config.setAllowedMethods(Collections.singletonList("*"));
                    config.setAllowedHeaders(Collections.singletonList("*"));
                    config.setAllowCredentials(false);                                  //JWT
                    config.setExposedHeaders(List.of("Authorization"));             //JWT
                    config.setMaxAge(3600L);
                    return config;
                }
            }))

            .csrf(csrf -> csrf.disable())

            .addFilterBefore(tokenValidationFilter, UsernamePasswordAuthenticationFilter.class)  //JWT

            .redirectToHttps(https -> https.disable())           // Only HTTP
            //.redirectToHttps(https -> https.requestMatchers(AnyRequestMatcher.INSTANCE))       // Only HTTPS

            .authorizeHttpRequests((requests) -> requests
                    .requestMatchers(HttpMethod.GET, "/login").denyAll()                // block GET /login
                    .requestMatchers(HttpMethod.POST, "/login").permitAll()             // allow POST /login
                    .requestMatchers("/account").hasAuthority("VIEWACCOUNT")
                    .requestMatchers("/balance").hasAnyAuthority("VIEWACCOUNT", "VIEWBALANCE")
                    .requestMatchers("/register", "/contactus", "/error").permitAll()
                    /*.requestMatchers("/account").hasRole("USER")
                    .requestMatchers("/balance").hasAnyRole("USER", "ADMIN")
                    .requestMatchers("/notices", "/contact", "/error", "/register").permitAll()*/
            )

        //.formLogin(withDefaults())        because we do not have UI form. We will call it from Angular via apis.

        .httpBasic(hbc -> hbc.authenticationEntryPoint(new CustomBasicAuthenticationEntryPoint()))  // to customise the 401 response for HTTP Basic auth

        .exceptionHandling(ehc -> ehc.accessDeniedHandler(new CustomAccessDeniedHandler())); // to customise 403 responses. Default is generic 403 page.

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // Only needed if you want to check for compromised/week passwords on registration.
    /*@Bean
    public CompromisedPasswordChecker compromisedPasswordChecker() {
        return new HaveIBeenPwnedRestApiPasswordChecker();
    }*/

}