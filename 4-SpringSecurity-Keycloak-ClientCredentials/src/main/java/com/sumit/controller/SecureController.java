package com.sumit.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecureController {

    @GetMapping("/sindetails")
    public ResponseEntity<String> sinDetails(Authentication authentication) {
        // if login through username & password
        if(authentication instanceof UsernamePasswordAuthenticationToken upAToken)
            System.out.println(upAToken.getName());

        // if login through social login
        if(authentication instanceof OAuth2AuthenticationToken oauth2AToken)
            System.out.println(oauth2AToken.getName());

        // if login through keycloak
        if(authentication instanceof JwtAuthenticationToken jwtAToken){
            // if client credential flow
            //System.out.println(jwtAToken.getToken().getClaim("client_id").toString());

            // if authorization code flow
            System.out.println(jwtAToken.getToken().getClaim("email").toString());
        }

        return ResponseEntity.ok("Hello user, I am a secured page. Your sin number is active.");
    }


}