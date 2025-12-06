package com.mba.ddd.payment.domain.service;

import com.mba.ddd.payment.domain.model.AuthorizationCode;
import com.mba.ddd.payment.domain.model.Payment;
import com.mba.ddd.payment.domain.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentConfirmationService {
    
    private static final Logger log = LoggerFactory.getLogger(PaymentConfirmationService.class);
    private final PaymentRepository paymentRepository;
    private final PaymentAuthorizationService authorizationService;
    
    public PaymentConfirmationService(PaymentRepository paymentRepository,
                                     PaymentAuthorizationService authorizationService) {
        this.paymentRepository = paymentRepository;
        this.authorizationService = authorizationService;
    }
    
    @Transactional
    public Payment processAndConfirm(Payment payment) {
        log.info("Processando e confirmando pagamento {}", payment.getId());
        
        try {
            // 1. Autorizar pagamento
            AuthorizationCode authCode = authorizationService.authorize(payment);
            payment.authorize(authCode);
            payment = paymentRepository.save(payment);
            
            log.info("Pagamento {} autorizado", payment.getId());
            
            // 2. Confirmar pagamento
            payment.confirm();
            payment = paymentRepository.save(payment);
            
            log.info("✅ Pagamento {} confirmado com sucesso", payment.getId());
            
            return payment;
            
        } catch (PaymentAuthorizationService.PaymentAuthorizationException e) {
            // Rejeitar pagamento se autorização falhar
            log.error("Erro na autorização do pagamento {}: {}", payment.getId(), e.getMessage());
            payment.reject(e.getMessage());
            payment = paymentRepository.save(payment);
            
            throw e;
        }
    }
}
