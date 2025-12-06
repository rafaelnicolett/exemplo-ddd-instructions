package com.mba.ddd.customer.application.usecase;

import com.mba.ddd.customer.application.dto.CreateCustomerRequest;
import com.mba.ddd.customer.application.dto.CustomerResponse;
import com.mba.ddd.customer.domain.model.CPF;
import com.mba.ddd.customer.domain.model.Customer;
import com.mba.ddd.customer.domain.model.CustomerName;
import com.mba.ddd.customer.domain.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateCustomerUseCase {
    
    private static final Logger log = LoggerFactory.getLogger(CreateCustomerUseCase.class);
    private final CustomerRepository customerRepository;
    
    public CreateCustomerUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    @Transactional
    public CustomerResponse execute(CreateCustomerRequest request) {
        log.info("Criando novo cliente com CPF: {}", request.cpf());
        
        // Criar value objects
        CPF cpf = new CPF(request.cpf());
        CustomerName name = new CustomerName(request.name());
        
        // Validar se CPF já existe
        if (customerRepository.existsByCpfValue(cpf.value())) {
            throw new IllegalArgumentException("CPF já cadastrado: " + cpf.formatted());
        }
        
        // Criar aggregate
        Customer customer = Customer.create(
            UUID.randomUUID().toString(),
            name,
            cpf
        );
        
        // Persistir
        customer = customerRepository.save(customer);
        
        log.info("Cliente criado com sucesso: {}", customer.getId());
        
        // Retornar DTO
        return CustomerResponse.from(customer);
    }
}
