package com.mba.ddd.customer.presentation.dto;

import com.mba.ddd.customer.application.dto.CustomerResponse;

import java.time.LocalDateTime;

public record CustomerApiResponse(
    String id,
    String name,
    String cpf,
    LocalDateTime createdAt
) {
    public static CustomerApiResponse from(CustomerResponse response) {
        return new CustomerApiResponse(
            response.id(),
            response.name(),
            response.cpf(),
            response.createdAt()
        );
    }
}
