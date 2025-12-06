package com.mba.ddd.payment.presentation.controller;

import com.mba.ddd.payment.application.dto.PaymentResponse;
import com.mba.ddd.payment.application.dto.ProcessPaymentRequest;
import com.mba.ddd.payment.application.usecase.FindPaymentByPurchaseUseCase;
import com.mba.ddd.payment.application.usecase.ProcessPaymentUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    
    private final ProcessPaymentUseCase processPaymentUseCase;
    private final FindPaymentByPurchaseUseCase findPaymentByPurchaseUseCase;
    
    public PaymentController(ProcessPaymentUseCase processPaymentUseCase,
                            FindPaymentByPurchaseUseCase findPaymentByPurchaseUseCase) {
        this.processPaymentUseCase = processPaymentUseCase;
        this.findPaymentByPurchaseUseCase = findPaymentByPurchaseUseCase;
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse processPayment(@Valid @RequestBody ProcessPaymentRequest request) {
        return processPaymentUseCase.execute(request);
    }
    
    @GetMapping("/purchase/{purchaseId}")
    public ResponseEntity<PaymentResponse> findByPurchase(@PathVariable String purchaseId) {
        PaymentResponse response = findPaymentByPurchaseUseCase.execute(purchaseId);
        return ResponseEntity.ok(response);
    }
}
