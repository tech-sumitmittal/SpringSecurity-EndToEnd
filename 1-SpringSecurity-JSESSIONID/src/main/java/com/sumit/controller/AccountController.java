package com.sumit.controller;

import com.sumit.entity.Accounts;
import com.sumit.repository.AccountsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/account")
public class AccountController {

    private final AccountsRepository accountsRepository;

    @GetMapping
    public List<Accounts> getAccountDetails() {
        // get logged in user email
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUserEmail = authentication.getName();

        // find account details by user
        return accountsRepository.findAllByCustomerEmail(loggedInUserEmail);
    }

}