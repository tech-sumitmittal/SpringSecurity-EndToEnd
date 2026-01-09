package com.sumit.config;

import com.sumit.exceptionhandling.CustomAccessDeniedHandler;
import com.sumit.exceptionhandling.CustomBasicAuthenticationEntryPoint;
import com.sumit.filter.CsrfCookieFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import java.util.Collections;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {

        http
            .securityContext(contextConfig -> contextConfig.requireExplicitSave(false))

            .sessionManagement(sessionConfig -> sessionConfig
                    .sessionCreationPolicy(SessionCreationPolicy.ALWAYS)
                    .invalidSessionUrl("/invalidSession"))

            .cors(corsConfig -> corsConfig.configurationSource(new CorsConfigurationSource() {
                @Override
                public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
                    CorsConfiguration config = new CorsConfiguration();
                    config.setAllowedOrigins(Collections.singletonList("http://localhost:4200"));
                    config.setAllowedMethods(Collections.singletonList("*"));
                    config.setAllowedHeaders(Collections.singletonList("*"));
                    config.setAllowCredentials(true);
                    config.setMaxAge(3600L);
                    return config;
                }
            }))

            .csrf(csrfConfig -> csrfConfig.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                    .ignoringRequestMatchers("/register", "/login", "/contactus")
                    .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))

        .   addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)             // to send CSRF tokens as cookies to Angular frontend

            .redirectToHttps(https -> https.disable())        // Only HTTP
            //.redirectToHttps(https -> https.requestMatchers(AnyRequestMatcher.INSTANCE))    // Only HTTPS

            .authorizeHttpRequests((requests) -> requests
                    .requestMatchers(HttpMethod.GET, "/login").denyAll()      // block GET /login
                    .requestMatchers(HttpMethod.POST, "/login").permitAll()   // allow POST /login
                    .requestMatchers("/account").hasAuthority("VIEWACCOUNT")
                    .requestMatchers("/balance").hasAnyAuthority("VIEWACCOUNT", "VIEWBALANCE")
                    .requestMatchers("/register", "/contactus", "/error", "/invalidSession").permitAll()
                    /*.requestMatchers("/account").hasRole("USER")
                    .requestMatchers("/balance").hasAnyRole("USER", "ADMIN")
                    .requestMatchers("/notices", "/contact", "/error", "/register", "/invalidSession").permitAll()*/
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