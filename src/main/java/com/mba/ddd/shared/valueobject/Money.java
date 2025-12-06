package com.mba.ddd.shared.valueobject;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Embeddable
public class Money {
    
    private BigDecimal amount;
    private String currency;
    
    // Construtor protegido para Hibernate
    protected Money() {
        this.amount = BigDecimal.ZERO;
        this.currency = "BRL";
    }
    
    public Money(BigDecimal amount, String currency) {
        Objects.requireNonNull(amount, "Valor não pode ser nulo");
        Objects.requireNonNull(currency, "Moeda não pode ser nula");
        
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor não pode ser negativo");
        }
        
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;
    }
    
    public static Money of(BigDecimal amount, String currency) {
        return new Money(amount, currency);
    }
    
    public static Money ofBRL(BigDecimal amount) {
        return new Money(amount, "BRL");
    }
    
    public static Money zero() {
        return new Money(BigDecimal.ZERO, "BRL");
    }
    
    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Não é possível somar valores de moedas diferentes");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }
    
    public Money multiply(int quantity) {
        return new Money(this.amount.multiply(BigDecimal.valueOf(quantity)), this.currency);
    }
    
    public boolean isGreaterThan(BigDecimal value) {
        return this.amount.compareTo(value) > 0;
    }
    
    public boolean isGreaterThanZero() {
        return this.amount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Money money)) return false;
        return Objects.equals(amount, money.amount) && 
               Objects.equals(currency, money.currency);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }
    
    @Override
    public String toString() {
        return currency + " " + amount;
    }
}
