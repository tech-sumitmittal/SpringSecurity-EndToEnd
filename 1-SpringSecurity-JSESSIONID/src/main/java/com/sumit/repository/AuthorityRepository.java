package com.sumit.repository;

import com.sumit.entity.Accounts;
import com.sumit.entity.Authority;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthorityRepository extends CrudRepository<Authority, Long> {

    Accounts findByCustomerId(long customerId);

}
