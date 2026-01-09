package com.sumit.service;

import com.sumit.entity.Authority;
import com.sumit.entity.Customer;
import com.sumit.repository.AuthorityRepository;
import com.sumit.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AuthorityRepository authorityRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    @Modifying
    public Customer registerUser(@RequestBody Customer customer) {
        // save customer
        String hashPwd = passwordEncoder.encode(customer.getPassword());
        customer.setPassword(hashPwd);
        Customer savedCustomer = customerRepository.save(customer);

        // save authorities
        authorityRepository.save(new Authority("VIEWACCOUNT", savedCustomer));
        authorityRepository.save(new Authority("VIEWBALANCE", savedCustomer));
        return savedCustomer;
    }

    public Customer fetchCustomerFromDB(String email) {
        Optional<Customer> optionalCustomer = customerRepository.findByEmail(email);
        return optionalCustomer.orElse(null);
    }

}