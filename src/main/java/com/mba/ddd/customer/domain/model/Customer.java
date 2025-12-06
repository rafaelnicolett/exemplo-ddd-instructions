package com.mba.ddd.customer.domain.model;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "customers")
@EntityListeners(AuditingEntityListener.class)
public class Customer {
    
    @Id
    private String id;
    
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "name", nullable = false))
    private CustomerName name;
    
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "cpf", nullable = false, unique = true))
    private CPF cpf;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Construtor protegido para Hibernate
    protected Customer() {
    }
    
    // Construtor privado - use factory methods
    private Customer(String id, CustomerName name, CPF cpf) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
        this.cpf = Objects.requireNonNull(cpf, "CPF não pode ser nulo");
    }
    
    // Factory method para criação
    public static Customer create(String id, CustomerName name, CPF cpf) {
        return new Customer(id, name, cpf);
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public CustomerName getName() {
        return name;
    }
    
    public CPF getCpf() {
        return cpf;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    // Métodos de negócio
    public void updateName(CustomerName newName) {
        this.name = Objects.requireNonNull(newName, "Nome não pode ser nulo");
    }
    
    // Equals e HashCode baseados no ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer customer)) return false;
        return Objects.equals(id, customer.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Customer{" +
                "id='" + id + '\'' +
                ", name=" + name.value() +
                ", cpf=" + cpf.formatted() +
                '}';
    }
}
