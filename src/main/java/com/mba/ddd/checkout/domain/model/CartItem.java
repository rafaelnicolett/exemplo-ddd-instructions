package com.mba.ddd.checkout.domain.model;

import com.mba.ddd.shared.valueobject.Money;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "cart_items")
public class CartItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(name = "product_id", nullable = false)
    private String productId;
    
    @Column(name = "product_name", nullable = false)
    private String productName;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "unit_price_amount", nullable = false)),
        @AttributeOverride(name = "currency", column = @Column(name = "unit_price_currency", nullable = false))
    })
    private Money unitPrice;
    
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "quantity", nullable = false))
    private Quantity quantity;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_id")
    private Purchase purchase;
    
    // Construtor protegido para Hibernate
    protected CartItem() {
    }
    
    private CartItem(String productId, String productName, Money unitPrice, Quantity quantity) {
        this.productId = Objects.requireNonNull(productId, "ID do produto não pode ser nulo");
        this.productName = Objects.requireNonNull(productName, "Nome do produto não pode ser nulo");
        this.unitPrice = Objects.requireNonNull(unitPrice, "Preço unitário não pode ser nulo");
        this.quantity = Objects.requireNonNull(quantity, "Quantidade não pode ser nula");
        
        if (!quantity.isPositive()) {
            throw new IllegalArgumentException("Quantidade deve ser positiva");
        }
    }
    
    public static CartItem create(String productId, String productName, Money unitPrice, Quantity quantity) {
        return new CartItem(productId, productName, unitPrice, quantity);
    }
    
    public Money calculateTotal() {
        return unitPrice.multiply(quantity.getValue());
    }
    
    public void increaseQuantity(Quantity additional) {
        this.quantity = this.quantity.add(additional);
    }
    
    void setPurchase(Purchase purchase) {
        this.purchase = purchase;
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public String getProductId() {
        return productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public Money getUnitPrice() {
        return unitPrice;
    }
    
    public Quantity getQuantity() {
        return quantity;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CartItem cartItem)) return false;
        return Objects.equals(id, cartItem.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "CartItem{" +
                "productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                '}';
    }
}
