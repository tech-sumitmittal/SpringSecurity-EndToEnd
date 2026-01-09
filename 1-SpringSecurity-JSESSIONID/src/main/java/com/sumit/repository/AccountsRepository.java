package com.sumit.repository;

import com.sumit.entity.Accounts;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountsRepository extends CrudRepository<Accounts, Long> {

    @Query(value = "SELECT a FROM Accounts a WHERE a.customer.email = :email")
    List<Accounts> findAllByCustomerEmail(@Param("email") String email);

}