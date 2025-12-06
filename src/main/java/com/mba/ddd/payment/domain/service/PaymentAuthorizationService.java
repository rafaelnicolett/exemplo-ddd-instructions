package com.mba.ddd.payment.domain.service;

import com.mba.ddd.payment.domain.model.AuthorizationCode;
import com.mba.ddd.payment.domain.model.Payment;
import com.mba.ddd.payment.domain.model.PaymentStatus;
import com.mba.ddd.payment.infrastructure.gateway.MockPaymentGateway;
import com.mba.ddd.shared.exception.DomainException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PaymentAuthorizationService {
    
    private static final Logger log = LoggerFactory.getLogger(PaymentAuthorizationService.class);
    private final MockPaymentGateway paymentGateway;
    
    public PaymentAuthorizationService(MockPaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }
    
    public AuthorizationCode authorize(Payment payment) {
        // Validar pré-condições
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException("Pagamento não está pendente");
        }
        
        log.info("Autorizando pagamento {} no gateway mock", payment.getId());
        
        // Comunicar com gateway mock
        MockPaymentGateway.AuthorizationResponse response = paymentGateway.authorize(
            payment.getAmount(),
            payment.getMethod(),
            payment.getCustomerInfo()
        );
        
        if (!response.isApproved()) {
            log.warn("Pagamento {} rejeitado pelo gateway", payment.getId());
            throw new PaymentAuthorizationException("Pagamento não autorizado: " + response.getReason());
        }
        
        log.info("Pagamento {} autorizado com código {}", payment.getId(), response.getCode());
        return new AuthorizationCode(response.getCode());
    }
    
    public static class PaymentAuthorizationException extends DomainException {
        public PaymentAuthorizationException(String message) {
            super(message);
        }
    }
}
