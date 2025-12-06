package com.mba.ddd.checkout.domain.service;

import com.mba.ddd.checkout.domain.model.Product;
import com.mba.ddd.checkout.domain.model.Quantity;
import org.springframework.stereotype.Service;

@Service
public class StockVerificationService {
    
    public void verifyAvailability(Product product, Quantity quantity) {
        if (!product.hasStock(quantity)) {
            throw new InsufficientStockException(
                String.format("Estoque insuficiente para produto '%s'. Disponível: %d, Solicitado: %d",
                    product.getName(),
                    product.getStock().getAvailable(),
                    quantity.getValue())
            );
        }
    }
    
    public static class InsufficientStockException extends RuntimeException {
        public InsufficientStockException(String message) {
            super(message);
        }
    }
}
