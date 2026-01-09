package com.sumit.controller;

import com.sumit.config.CustomUserDetailsService;
import com.sumit.config.JwtUtils;
import com.sumit.dto.LoginDTO;
import com.sumit.entity.Customer;
import com.sumit.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final CustomerService customerService;
    private final JwtUtils jwtUtils;
    private final CustomUserDetailsService userDetailsService;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody Customer customer) {
        try {
            Customer savedCustomer = customerService.registerUser(customer);
            if (savedCustomer.getId() > 0)
                return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully!!");
            else
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User registration failed");

        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An exception occurred: " + ex.getMessage());
        }
    }


    // LoginController
    //           ↓
    // AuthenticationManager
    //           ↓
    // AuthenticationProvider(DaoAuthenticationProvider)
    //           ↓
    // CustomUserDetailsService.loadUserByUsername()        +        PasswordEncoder

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginDTO dto) {
        try {
            // Authenticate user
            authenticationManager.authenticate( new UsernamePasswordAuthenticationToken( dto.getUsername(), dto.getPassword()) );

            // If successful, fetch customer info and generate JWT token
            UserDetails userDetails = userDetailsService.loadUserByUsername(dto.getUsername());
            String token = jwtUtils.generateToken(userDetails);

            return ResponseEntity.ok( Map.of( "token", token, "username", userDetails.getUsername()));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        }
    }

}