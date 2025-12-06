package com.mba.ddd.payment.domain.repository;

import com.mba.ddd.payment.domain.model.Payment;
import com.mba.ddd.payment.domain.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {
    
    Optional<Payment> findByPurchaseId(String purchaseId);
    
    List<Payment> findByCustomerInfoCpfValue(String cpf);
    
    List<Payment> findByStatus(PaymentStatus status);
}
