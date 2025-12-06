package com.mba.ddd.customer.infrastructure.config;

import com.mba.ddd.customer.domain.model.CPF;
import com.mba.ddd.customer.domain.model.Customer;
import com.mba.ddd.customer.domain.model.CustomerName;
import com.mba.ddd.customer.domain.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Order(1) // Executa primeiro
public class CustomerDataLoader implements CommandLineRunner {
    
    private static final Logger log = LoggerFactory.getLogger(CustomerDataLoader.class);
    private final CustomerRepository customerRepository;
    
    public CustomerDataLoader(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    @Override
    public void run(String... args) {
        if (customerRepository.count() == 0) {
            log.info("Carregando dados de exemplo de clientes...");
            
            Customer customer1 = Customer.create(
                UUID.randomUUID().toString(),
                new CustomerName("João Silva"),
                new CPF("11144477735") // CPF válido
            );
            
            Customer customer2 = Customer.create(
                UUID.randomUUID().toString(),
                new CustomerName("Maria Santos"),
                new CPF("52998224725") // CPF válido
            );
            
            customerRepository.saveAll(List.of(customer1, customer2));
            
            log.info("✅ Dados de exemplo carregados: {} clientes", customerRepository.count());
            log.info("   - João Silva (CPF: {})", customer1.getCpf().formatted());
            log.info("   - Maria Santos (CPF: {})", customer2.getCpf().formatted());
        } else {
            log.info("Dados de clientes já existem no banco. Carregamento ignorado.");
        }
    }
}
