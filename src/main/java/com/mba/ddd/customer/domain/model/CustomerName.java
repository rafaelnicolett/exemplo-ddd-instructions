package com.mba.ddd.customer.domain.model;

import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public record CustomerName(String value) {
    
    public CustomerName {
        Objects.requireNonNull(value, "Nome não pode ser nulo");
        
        String trimmed = value.trim();
        
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio");
        }
        
        if (trimmed.length() < 3) {
            throw new IllegalArgumentException("Nome deve ter no mínimo 3 caracteres");
        }
        
        if (trimmed.length() > 100) {
            throw new IllegalArgumentException("Nome deve ter no máximo 100 caracteres");
        }
        
        value = trimmed;
    }
    
    // Construtor sem argumentos para Hibernate
    public CustomerName() {
        this("Unknown");
    }
}
