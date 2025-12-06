package com.mba.ddd.payment.application.usecase;

import com.mba.ddd.customer.domain.model.CPF;
import com.mba.ddd.customer.domain.model.CustomerName;
import com.mba.ddd.payment.application.dto.PaymentResponse;
import com.mba.ddd.payment.application.dto.ProcessPaymentRequest;
import com.mba.ddd.payment.domain.model.CustomerInfo;
import com.mba.ddd.payment.domain.model.Payment;
import com.mba.ddd.payment.domain.model.PaymentMethod;
import com.mba.ddd.payment.domain.repository.PaymentRepository;
import com.mba.ddd.payment.domain.service.PaymentConfirmationService;
import com.mba.ddd.shared.valueobject.Money;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProcessPaymentUseCase {
    
    private static final Logger log = LoggerFactory.getLogger(ProcessPaymentUseCase.class);
    private final PaymentRepository paymentRepository;
    private final PaymentConfirmationService confirmationService;
    
    public ProcessPaymentUseCase(PaymentRepository paymentRepository,
                                PaymentConfirmationService confirmationService) {
        this.paymentRepository = paymentRepository;
        this.confirmationService = confirmationService;
    }
    
    @Transactional
    public PaymentResponse execute(ProcessPaymentRequest request) {
        log.info("Processando pagamento para compra {}", request.purchaseId());
        
        // 1. Criar value objects
        Money amount = Money.ofBRL(request.amount());
        PaymentMethod method = PaymentMethod.valueOf(request.method());
        CustomerInfo customerInfo = new CustomerInfo(
            new CustomerName(request.customerName()),
            new CPF(request.customerCpf())
        );
        
        // 2. Criar payment aggregate
        Payment payment = Payment.create(
            UUID.randomUUID().toString(),
            request.purchaseId(),
            amount,
            method,
            customerInfo
        );
        
        // 3. Salvar estado inicial
        payment = paymentRepository.save(payment);
        
        // 4. Processar e confirmar pagamento
        payment = confirmationService.processAndConfirm(payment);
        
        log.info("Pagamento {} processado com status {}", payment.getId(), payment.getStatus());
        
        return PaymentResponse.from(payment);
    }
}
