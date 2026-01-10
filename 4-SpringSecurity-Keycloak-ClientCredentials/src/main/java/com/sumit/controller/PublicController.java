package com.sumit.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicController {

    @GetMapping("/contactdetails")
    public ResponseEntity<String> contactdetails(Authentication authentication) {
        // if login through username & password
        if(authentication instanceof UsernamePasswordAuthenticationToken upAToken)
            System.out.println(upAToken);

        // if login through social login
        if(authentication instanceof OAuth2AuthenticationToken oauth2AToken)
            System.out.println(oauth2AToken);

        return ResponseEntity.ok("Hello user, Please reach out to us at sumit@google.com.");
    }

}