package com.mba.ddd.checkout.domain.repository;

import com.mba.ddd.checkout.domain.model.Purchase;
import com.mba.ddd.checkout.domain.model.PurchaseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, String> {
    
    List<Purchase> findByCustomerId(String customerId);
    
    List<Purchase> findByStatus(PurchaseStatus status);
}
