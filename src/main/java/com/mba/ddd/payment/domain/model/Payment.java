package com.mba.ddd.payment.domain.model;

import com.mba.ddd.shared.valueobject.Money;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "payments")
@EntityListeners(AuditingEntityListener.class)
public class Payment {
    
    @Id
    private String id;
    
    @Column(name = "purchase_id", nullable = false)
    private String purchaseId;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "payment_amount", nullable = false)),
        @AttributeOverride(name = "currency", column = @Column(name = "payment_currency", nullable = false))
    })
    private Money amount;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod method;
    
    @Embedded
    private CustomerInfo customerInfo;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;
    
    @Embedded
    @AttributeOverride(name = "code", column = @Column(name = "authorization_code"))
    private AuthorizationCode authorizationCode;
    
    @Column(name = "rejection_reason")
    private String rejectionReason;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Construtor protegido para Hibernate
    protected Payment() {
    }
    
    private Payment(String id, String purchaseId, Money amount, PaymentMethod method, CustomerInfo customerInfo) {
        // Validar pré-condições e invariantes
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.purchaseId = Objects.requireNonNull(purchaseId, "ID da compra não pode ser nulo");
        this.amount = Objects.requireNonNull(amount, "Valor não pode ser nulo");
        this.method = Objects.requireNonNull(method, "Método de pagamento não pode ser nulo");
        this.customerInfo = Objects.requireNonNull(customerInfo, "Informações do cliente não podem ser nulas");
        
        // Invariante: valor > 0
        if (!amount.isGreaterThan(BigDecimal.ZERO)) {
            throw new IllegalArgumentException("Valor do pagamento deve ser maior que zero");
        }
        
        this.status = PaymentStatus.PENDING;
    }
    
    public static Payment create(String id, String purchaseId, Money amount, 
                                 PaymentMethod method, CustomerInfo customerInfo) {
        return new Payment(id, purchaseId, amount, method, customerInfo);
    }
    
    // Método de negócio que protege invariantes
    public void authorize(AuthorizationCode code) {
        // Invariante: só pode autorizar se estiver pendente
        if (this.status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                "Pagamento só pode ser autorizado quando pendente. Status atual: " + this.status
            );
        }
        
        // Invariante: método deve ser válido
        if (!method.isValid()) {
            throw new IllegalStateException("Método de pagamento inválido");
        }
        
        this.authorizationCode = Objects.requireNonNull(code, "Código de autorização não pode ser nulo");
        this.status = PaymentStatus.AUTHORIZED;
        this.rejectionReason = null;
    }
    
    // Método de negócio que protege invariantes
    public void confirm() {
        // Invariante: só confirma se autorizado
        if (this.status != PaymentStatus.AUTHORIZED) {
            throw new IllegalStateException(
                "Pagamento só pode ser confirmado após autorização. Status atual: " + this.status
            );
        }
        
        this.status = PaymentStatus.CONFIRMED;
    }
    
    public void reject(String reason) {
        // Invariante: pagamento confirmado não pode ser rejeitado
        if (this.status == PaymentStatus.CONFIRMED) {
            throw new IllegalStateException("Pagamento confirmado não pode ser rejeitado");
        }
        
        this.status = PaymentStatus.REJECTED;
        this.rejectionReason = Objects.requireNonNull(reason, "Motivo da rejeição não pode ser nulo");
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public String getPurchaseId() {
        return purchaseId;
    }
    
    public Money getAmount() {
        return amount;
    }
    
    public PaymentMethod getMethod() {
        return method;
    }
    
    public CustomerInfo getCustomerInfo() {
        return customerInfo;
    }
    
    public PaymentStatus getStatus() {
        return status;
    }
    
    public Optional<AuthorizationCode> getAuthorizationCode() {
        return Optional.ofNullable(authorizationCode);
    }
    
    public Optional<String> getRejectionReason() {
        return Optional.ofNullable(rejectionReason);
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public boolean isConfirmed() {
        return status == PaymentStatus.CONFIRMED;
    }
    
    public boolean isPending() {
        return status == PaymentStatus.PENDING;
    }
    
    public boolean isAuthorized() {
        return status == PaymentStatus.AUTHORIZED;
    }
    
    public boolean isRejected() {
        return status == PaymentStatus.REJECTED;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Payment payment)) return false;
        return Objects.equals(id, payment.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Payment{" +
                "id='" + id + '\'' +
                ", purchaseId='" + purchaseId + '\'' +
                ", amount=" + amount +
                ", method=" + method +
                ", status=" + status +
                '}';
    }
}
