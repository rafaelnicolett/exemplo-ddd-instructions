package com.mba.ddd.payment.domain.model;

import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class AuthorizationCode {
    
    private String code;
    
    // Construtor protegido para Hibernate
    protected AuthorizationCode() {
        this.code = "";
    }
    
    public AuthorizationCode(String code) {
        Objects.requireNonNull(code, "Código de autorização não pode ser nulo");
        
        if (code.trim().isEmpty()) {
            throw new IllegalArgumentException("Código de autorização não pode ser vazio");
        }
        
        this.code = code.trim().toUpperCase();
    }
    
    public static AuthorizationCode of(String code) {
        return new AuthorizationCode(code);
    }
    
    public String getCode() {
        return code;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuthorizationCode that)) return false;
        return Objects.equals(code, that.code);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
    
    @Override
    public String toString() {
        return code;
    }
}
