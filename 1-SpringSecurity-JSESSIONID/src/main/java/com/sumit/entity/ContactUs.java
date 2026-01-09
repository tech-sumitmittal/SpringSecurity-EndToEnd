package com.sumit.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class ContactUs {

	@Id
	private String contactId;

	private String contactName;

	private String contactEmail;
	
	private String subject;

	private String message;

	private LocalDateTime createdAt = LocalDateTime.now();
	
}