package com.sumit.config;

import com.sumit.entity.Customer;
import com.sumit.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    // This implements UserDetailsService and is used by DaoAuthenticationProvider and JwtTokenValidationFilter.

    // LoginController
    //           ↓
    // AuthenticationManager
    //           ↓
    // AuthenticationProvider(DaoAuthenticationProvider)
    //           ↓
    // CustomUserDetailsService.loadUserByUsername()        +        PasswordEncoder

    private final CustomerRepository customerRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // get customer from DB
        Customer customer = customerRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User details not found for the user: " + username));

        // DB authorities -> Spring GrandAuthority
        List<GrantedAuthority> authorities = customer.getAuthorities().stream().map(authority -> new SimpleGrantedAuthority(authority.getName())).collect(Collectors.toList());

        // DB Customer -> Spring Security User
        return new User(customer.getEmail(), customer.getPassword(), authorities);
    }

}