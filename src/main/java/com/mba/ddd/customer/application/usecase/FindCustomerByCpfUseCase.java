package com.mba.ddd.customer.application.usecase;

import com.mba.ddd.customer.application.dto.CustomerResponse;
import com.mba.ddd.customer.domain.model.Customer;
import com.mba.ddd.customer.domain.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindCustomerByCpfUseCase {
    
    private static final Logger log = LoggerFactory.getLogger(FindCustomerByCpfUseCase.class);
    private final CustomerRepository customerRepository;
    
    public FindCustomerByCpfUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    @Transactional(readOnly = true)
    public CustomerResponse execute(String cpf) {
        log.info("Buscando cliente por CPF: {}", cpf);
        
        // Normalizar CPF (remover pontos e traços)
        String cleanedCpf = cpf.replaceAll("\\D", "");
        
        Customer customer = customerRepository.findByCpfValue(cleanedCpf)
            .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado com CPF: " + cpf));
        
        return CustomerResponse.from(customer);
    }
}
