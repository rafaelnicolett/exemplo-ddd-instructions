package com.mba.ddd.customer.domain.repository;

import com.mba.ddd.customer.domain.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {
    
    Optional<Customer> findByCpfValue(String cpf);
    
    boolean existsByCpfValue(String cpf);
}
