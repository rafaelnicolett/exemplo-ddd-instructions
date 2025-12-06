package com.mba.ddd.payment.application.usecase;

import com.mba.ddd.payment.application.dto.PaymentResponse;
import com.mba.ddd.payment.domain.model.Payment;
import com.mba.ddd.payment.domain.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindPaymentByPurchaseUseCase {
    
    private static final Logger log = LoggerFactory.getLogger(FindPaymentByPurchaseUseCase.class);
    private final PaymentRepository paymentRepository;
    
    public FindPaymentByPurchaseUseCase(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }
    
    @Transactional(readOnly = true)
    public PaymentResponse execute(String purchaseId) {
        log.info("Buscando pagamento para compra {}", purchaseId);
        
        Payment payment = paymentRepository.findByPurchaseId(purchaseId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Pagamento não encontrado para compra: " + purchaseId
            ));
        
        return PaymentResponse.from(payment);
    }
}
