package com.sumit.controller;

import com.sumit.dto.LoginDTO;
import com.sumit.entity.Customer;
import com.sumit.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final CustomerService customerService;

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
            // Authenticate user and store the authentication in the SecurityContext
            Authentication authentication = authenticationManager.authenticate( new UsernamePasswordAuthenticationToken( dto.getUsername(), dto.getPassword()) );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // If successful, fetch customer info
            Customer customer = customerService.fetchCustomerFromDB(authentication.getName());
            return ResponseEntity.ok(customer);
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        request.getSession().invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok("Logged out");
    }

}