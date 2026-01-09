package com.sumit.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/secure")
public class SecureController {

    @GetMapping("/sin")
    public String getSIN(Authentication authentication) {
        return "sin.html";
    }

}