package com.sumit.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.sumit.entity.ContactUs;

@Repository
public interface ContactUsRepository extends CrudRepository<ContactUs, String> {
	
	
}
