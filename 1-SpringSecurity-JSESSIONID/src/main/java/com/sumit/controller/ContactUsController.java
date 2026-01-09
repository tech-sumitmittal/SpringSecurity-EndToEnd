package com.sumit.controller;

import com.sumit.entity.ContactUs;
import com.sumit.repository.ContactUsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Random;

@RestController
@RequiredArgsConstructor
public class ContactUsController {

    private final ContactUsRepository contactRepository;

    @PostMapping("/contactus")
    public ContactUs saveContactInquiryDetails(@RequestBody ContactUs contact) {
        contact.setContactId(getServiceReqNumber());
        return contactRepository.save(contact);
    }

    public String getServiceReqNumber() {
        Random random = new Random();
        int ranNum = random.nextInt(999999999 - 9999) + 9999;
        return "SR" + ranNum;
    }
}