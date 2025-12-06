package com.mba.ddd.checkout.domain.model;

import com.mba.ddd.shared.valueobject.Money;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "purchases")
@EntityListeners(AuditingEntityListener.class)
public class Purchase {
    
    @Id
    private String id;
    
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    
    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseStatus status;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Construtor protegido para Hibernate
    protected Purchase() {
    }
    
    private Purchase(String id, String customerId) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.customerId = Objects.requireNonNull(customerId, "ID do cliente não pode ser nulo");
        this.status = PurchaseStatus.CART;
        this.items = new ArrayList<>();
    }
    
    public static Purchase create(String id, String customerId) {
        return new Purchase(id, customerId);
    }
    
    public void addItem(CartItem item) {
        Objects.requireNonNull(item, "Item não pode ser nulo");
        
        // Proteger invariante: quantidade deve ser positiva
        if (!item.getQuantity().isPositive()) {
            throw new IllegalArgumentException("Quantidade deve ser positiva");
        }
        
        item.setPurchase(this);
        this.items.add(item);
    }
    
    public Money calculateTotal() {
        // Invariante: carrinho deve ter pelo menos um item
        if (items.isEmpty()) {
            throw new IllegalStateException("Carrinho vazio não pode calcular total");
        }
        
        Money total = Money.zero();
        for (CartItem item : items) {
            total = total.add(item.calculateTotal());
        }
        return total;
    }
    
    public void checkout() {
        // Invariante: deve ter pelo menos um item
        if (items.isEmpty()) {
            throw new IllegalStateException("Não é possível finalizar compra com carrinho vazio");
        }
        
        if (this.status != PurchaseStatus.CART) {
            throw new IllegalStateException("Compra já foi finalizada");
        }
        
        this.status = PurchaseStatus.CHECKOUT;
    }
    
    public void confirm() {
        if (this.status != PurchaseStatus.CHECKOUT) {
            throw new IllegalStateException("Compra deve estar em checkout para ser confirmada");
        }
        
        this.status = PurchaseStatus.CONFIRMED;
    }
    
    public void cancel() {
        if (this.status == PurchaseStatus.CONFIRMED) {
            throw new IllegalStateException("Compra confirmada não pode ser cancelada");
        }
        
        this.status = PurchaseStatus.CANCELLED;
    }
    
    public boolean hasItems() {
        return !items.isEmpty();
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public String getCustomerId() {
        return customerId;
    }
    
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }
    
    public PurchaseStatus getStatus() {
        return status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Purchase purchase)) return false;
        return Objects.equals(id, purchase.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Purchase{" +
                "id='" + id + '\'' +
                ", customerId='" + customerId + '\'' +
                ", items=" + items.size() +
                ", status=" + status +
                '}';
    }
}
