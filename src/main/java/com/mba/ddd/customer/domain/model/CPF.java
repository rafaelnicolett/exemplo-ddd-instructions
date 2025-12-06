package com.mba.ddd.customer.domain.model;

import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public record CPF(String value) {
    
    public CPF {
        Objects.requireNonNull(value, "CPF não pode ser nulo");
        String cleaned = value.replaceAll("\\D", "");
        
        if (cleaned.length() != 11) {
            throw new IllegalArgumentException("CPF deve conter 11 dígitos");
        }
        
        if (!isValid(cleaned)) {
            throw new IllegalArgumentException("CPF inválido");
        }
        
        value = cleaned;
    }
    
    // Construtor sem argumentos para Hibernate
    public CPF() {
        this("00000000000");
    }
    
    private static boolean isValid(String cpf) {
        // Rejeita CPFs com todos os dígitos iguais
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        
        int[] digits = cpf.chars().map(c -> c - '0').toArray();
        
        // Validação do primeiro dígito verificador
        int sum1 = 0;
        for (int i = 0; i < 9; i++) {
            sum1 += digits[i] * (10 - i);
        }
        int digit1 = 11 - (sum1 % 11);
        if (digit1 >= 10) digit1 = 0;
        
        // Validação do segundo dígito verificador
        int sum2 = 0;
        for (int i = 0; i < 10; i++) {
            sum2 += digits[i] * (11 - i);
        }
        int digit2 = 11 - (sum2 % 11);
        if (digit2 >= 10) digit2 = 0;
        
        return digits[9] == digit1 && digits[10] == digit2;
    }
    
    public String formatted() {
        return value.substring(0, 3) + "." +
               value.substring(3, 6) + "." +
               value.substring(6, 9) + "-" +
               value.substring(9, 11);
    }
}
