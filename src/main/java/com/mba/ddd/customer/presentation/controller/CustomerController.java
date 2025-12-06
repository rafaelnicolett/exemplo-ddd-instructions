package com.mba.ddd.customer.presentation.controller;

import com.mba.ddd.customer.application.dto.CreateCustomerRequest;
import com.mba.ddd.customer.application.dto.CustomerResponse;
import com.mba.ddd.customer.application.usecase.CreateCustomerUseCase;
import com.mba.ddd.customer.application.usecase.FindCustomerByCpfUseCase;
import com.mba.ddd.customer.presentation.dto.CreateCustomerApiRequest;
import com.mba.ddd.customer.presentation.dto.CustomerApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    
    private final CreateCustomerUseCase createCustomerUseCase;
    private final FindCustomerByCpfUseCase findCustomerByCpfUseCase;
    
    public CustomerController(CreateCustomerUseCase createCustomerUseCase,
                            FindCustomerByCpfUseCase findCustomerByCpfUseCase) {
        this.createCustomerUseCase = createCustomerUseCase;
        this.findCustomerByCpfUseCase = findCustomerByCpfUseCase;
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerApiResponse create(@Valid @RequestBody CreateCustomerApiRequest request) {
        CreateCustomerRequest useCaseRequest = new CreateCustomerRequest(
            request.name(),
            request.cpf()
        );
        
        CustomerResponse response = createCustomerUseCase.execute(useCaseRequest);
        
        return CustomerApiResponse.from(response);
    }
    
    @GetMapping("/cpf/{cpf}")
    public ResponseEntity<CustomerApiResponse> findByCpf(@PathVariable String cpf) {
        CustomerResponse response = findCustomerByCpfUseCase.execute(cpf);
        return ResponseEntity.ok(CustomerApiResponse.from(response));
    }
}
