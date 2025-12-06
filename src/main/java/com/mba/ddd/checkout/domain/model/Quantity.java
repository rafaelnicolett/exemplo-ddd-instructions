package com.mba.ddd.checkout.domain.model;

import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Quantity {
    
    private int value;
    
    // Construtor protegido para Hibernate
    protected Quantity() {
        this.value = 1;
    }
    
    public Quantity(int value) {
        if (value <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        this.value = value;
    }
    
    public static Quantity of(int value) {
        return new Quantity(value);
    }
    
    public boolean isPositive() {
        return value > 0;
    }
    
    public Quantity add(Quantity other) {
        return new Quantity(this.value + other.value);
    }
    
    public int getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Quantity quantity)) return false;
        return value == quantity.value;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
