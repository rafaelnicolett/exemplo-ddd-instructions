package com.mba.ddd.checkout.domain.model;

public enum PurchaseStatus {
    CART,           // Carrinho de compras (em construção)
    CHECKOUT,       // Finalizado, aguardando pagamento
    CONFIRMED,      // Confirmado após pagamento
    CANCELLED       // Cancelado
}
