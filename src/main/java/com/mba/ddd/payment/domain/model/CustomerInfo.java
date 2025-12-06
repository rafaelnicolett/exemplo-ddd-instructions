package com.mba.ddd.payment.domain.model;

import com.mba.ddd.customer.domain.model.CPF;
import com.mba.ddd.customer.domain.model.CustomerName;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

import java.util.Objects;

@Embeddable
public class CustomerInfo {
    
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "customer_name", nullable = false))
    private CustomerName name;
    
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "customer_cpf", nullable = false))
    private CPF cpf;
    
    // Construtor protegido para Hibernate
    protected CustomerInfo() {
    }
    
    public CustomerInfo(CustomerName name, CPF cpf) {
        this.name = Objects.requireNonNull(name, "Nome do cliente não pode ser nulo");
        this.cpf = Objects.requireNonNull(cpf, "CPF do cliente não pode ser nulo");
    }
    
    public static CustomerInfo of(CustomerName name, CPF cpf) {
        return new CustomerInfo(name, cpf);
    }
    
    public CustomerName getName() {
        return name;
    }
    
    public CPF getCpf() {
        return cpf;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CustomerInfo that)) return false;
        return Objects.equals(name, that.name) && Objects.equals(cpf, that.cpf);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(name, cpf);
    }
    
    @Override
    public String toString() {
        return "CustomerInfo{" +
                "name=" + name.value() +
                ", cpf=" + cpf.formatted() +
                '}';
    }
}
