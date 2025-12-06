package com.mba.ddd.checkout.domain.model;

import com.mba.ddd.shared.valueobject.Money;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "products")
@EntityListeners(AuditingEntityListener.class)
public class Product {
    
    @Id
    private String id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "price_amount", nullable = false)),
        @AttributeOverride(name = "currency", column = @Column(name = "price_currency", nullable = false))
    })
    private Money price;
    
    @Embedded
    @AttributeOverride(name = "available", column = @Column(name = "stock_available", nullable = false))
    private Stock stock;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Construtor protegido para Hibernate
    protected Product() {
    }
    
    private Product(String id, String name, String description, Money price, Stock stock) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
        this.description = description;
        this.price = Objects.requireNonNull(price, "Preço não pode ser nulo");
        this.stock = Objects.requireNonNull(stock, "Estoque não pode ser nulo");
    }
    
    public static Product create(String id, String name, String description, Money price, Stock stock) {
        return new Product(id, name, description, price, stock);
    }
    
    public boolean hasStock(Quantity quantity) {
        return stock.hasAvailability(quantity);
    }
    
    public void decreaseStock(Quantity quantity) {
        this.stock = stock.decrease(quantity);
    }
    
    public void increaseStock(Quantity quantity) {
        this.stock = stock.increase(quantity);
    }
    
    public void updatePrice(Money newPrice) {
        this.price = Objects.requireNonNull(newPrice, "Preço não pode ser nulo");
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public Money getPrice() {
        return price;
    }
    
    public Stock getStock() {
        return stock;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        return Objects.equals(id, product.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                '}';
    }
}
