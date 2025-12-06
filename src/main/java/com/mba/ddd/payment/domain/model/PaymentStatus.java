package com.mba.ddd.payment.domain.model;

public enum PaymentStatus {
    PENDING("Pendente"),
    AUTHORIZED("Autorizado"),
    CONFIRMED("Confirmado"),
    REJECTED("Rejeitado");
    
    private final String description;
    
    PaymentStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
