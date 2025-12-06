package com.mba.ddd.checkout.domain.model;

import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Stock {
    
    private int available;
    
    // Construtor protegido para Hibernate
    protected Stock() {
        this.available = 0;
    }
    
    public Stock(int available) {
        if (available < 0) {
            throw new IllegalArgumentException("Estoque não pode ser negativo");
        }
        this.available = available;
    }
    
    public static Stock of(int available) {
        return new Stock(available);
    }
    
    public static Stock empty() {
        return new Stock(0);
    }
    
    public boolean hasAvailability(Quantity quantity) {
        return this.available >= quantity.getValue();
    }
    
    public boolean isAvailable() {
        return this.available > 0;
    }
    
    public Stock decrease(Quantity quantity) {
        if (!hasAvailability(quantity)) {
            throw new IllegalStateException("Estoque insuficiente");
        }
        return new Stock(this.available - quantity.getValue());
    }
    
    public Stock increase(Quantity quantity) {
        return new Stock(this.available + quantity.getValue());
    }
    
    public int getAvailable() {
        return available;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Stock stock)) return false;
        return available == stock.available;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(available);
    }
    
    @Override
    public String toString() {
        return available + " unidades";
    }
}
