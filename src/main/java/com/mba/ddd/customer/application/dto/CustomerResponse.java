package com.mba.ddd.customer.application.dto;

import com.mba.ddd.customer.domain.model.Customer;

import java.time.LocalDateTime;

public record CustomerResponse(
    String id,
    String name,
    String cpf,
    LocalDateTime createdAt
) {
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
            customer.getId(),
            customer.getName().value(),
            customer.getCpf().formatted(),
            customer.getCreatedAt()
        );
    }
}
