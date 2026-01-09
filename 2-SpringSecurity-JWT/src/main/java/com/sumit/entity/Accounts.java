package com.sumit.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class Accounts {

	@Id
	private long accountNumber;

	private String accountType;

	private String branchAddress;

	private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)   // many accounts → one customer
    @JoinColumn(name = "customer_id")
    private Customer customer;

}