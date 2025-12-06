package com.mba.ddd.customer.application.dto;

public record CreateCustomerRequest(
    String name,
    String cpf
) {}
