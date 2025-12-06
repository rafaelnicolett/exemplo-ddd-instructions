package com.mba.ddd.payment.infrastructure.gateway;

import com.mba.ddd.payment.domain.model.CustomerInfo;
import com.mba.ddd.payment.domain.model.PaymentMethod;
import com.mba.ddd.shared.valueobject.Money;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.UUID;

@Service
public class MockPaymentGateway {
    
    private static final Logger log = LoggerFactory.getLogger(MockPaymentGateway.class);
    private final Random random = new Random();
    
    public AuthorizationResponse authorize(Money amount, PaymentMethod method, CustomerInfo customerInfo) {
        log.info("[MOCK GATEWAY] Processando autorização de {} via {} para cliente {}", 
            amount, method.getDescription(), customerInfo.getName().value());
        
        // Simular delay de rede
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 90% de aprovação, 10% de rejeição
        boolean approved = random.nextInt(100) < 90;
        
        if (approved) {
            String code = "AUTH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            log.info("[MOCK GATEWAY] ✅ Autorizado: {}", code);
            return new AuthorizationResponse(true, code, null);
        } else {
            String reason = getRejectionReason();
            log.warn("[MOCK GATEWAY] ❌ Rejeitado: {}", reason);
            return new AuthorizationResponse(false, null, reason);
        }
    }
    
    private String getRejectionReason() {
        String[] reasons = {
            "Saldo insuficiente",
            "Cartão bloqueado",
            "Dados inválidos",
            "Limite excedido",
            "Cartão vencido"
        };
        return reasons[random.nextInt(reasons.length)];
    }
    
    public static class AuthorizationResponse {
        private final boolean approved;
        private final String code;
        private final String reason;
        
        public AuthorizationResponse(boolean approved, String code, String reason) {
            this.approved = approved;
            this.code = code;
            this.reason = reason;
        }
        
        public boolean isApproved() {
            return approved;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getReason() {
            return reason;
        }
    }
}
