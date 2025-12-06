package com.mba.ddd.checkout.domain.service;

import com.mba.ddd.checkout.domain.model.Purchase;
import com.mba.ddd.shared.valueobject.Money;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PriceCalculationService {
    
    public Money calculatePurchaseTotal(Purchase purchase) {
        if (!purchase.hasItems()) {
            return Money.zero();
        }
        
        return purchase.calculateTotal();
    }
    
    public Money applyDiscount(Money originalPrice, BigDecimal discountPercentage) {
        if (discountPercentage.compareTo(BigDecimal.ZERO) < 0 || 
            discountPercentage.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("Desconto deve estar entre 0 e 100%");
        }
        
        BigDecimal discount = originalPrice.getAmount()
            .multiply(discountPercentage)
            .divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
        
        BigDecimal finalAmount = originalPrice.getAmount().subtract(discount);
        
        return Money.ofBRL(finalAmount);
    }
}
