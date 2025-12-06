package com.mba.ddd.checkout.infrastructure.config;

import com.mba.ddd.checkout.domain.model.Product;
import com.mba.ddd.checkout.domain.model.Stock;
import com.mba.ddd.checkout.domain.repository.ProductRepository;
import com.mba.ddd.shared.valueobject.Money;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
@Order(2) // Executa após CustomerDataLoader
public class ProductDataLoader implements CommandLineRunner {
    
    private static final Logger log = LoggerFactory.getLogger(ProductDataLoader.class);
    private final ProductRepository productRepository;
    
    public ProductDataLoader(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            log.info("Carregando dados de exemplo de produtos...");
            
            Product product1 = Product.create(
                UUID.randomUUID().toString(),
                "Notebook Dell Inspiron 15",
                "Notebook com processador Intel Core i5, 8GB RAM, 256GB SSD",
                Money.ofBRL(new BigDecimal("2999.90")),
                Stock.of(15)
            );
            
            Product product2 = Product.create(
                UUID.randomUUID().toString(),
                "Mouse Logitech MX Master 3",
                "Mouse sem fio ergonômico com sensor de alta precisão",
                Money.ofBRL(new BigDecimal("459.90")),
                Stock.of(50)
            );
            
            Product product3 = Product.create(
                UUID.randomUUID().toString(),
                "Teclado Mecânico Keychron K2",
                "Teclado mecânico sem fio com switches Gateron Brown",
                Money.ofBRL(new BigDecimal("599.00")),
                Stock.of(30)
            );
            
            Product product4 = Product.create(
                UUID.randomUUID().toString(),
                "Monitor LG UltraWide 29\"",
                "Monitor 29 polegadas UltraWide Full HD IPS",
                Money.ofBRL(new BigDecimal("1299.00")),
                Stock.of(8)
            );
            
            Product product5 = Product.create(
                UUID.randomUUID().toString(),
                "Webcam Logitech C920",
                "Webcam Full HD 1080p com microfone estéreo",
                Money.ofBRL(new BigDecimal("399.90")),
                Stock.of(20)
            );
            
            Product product6 = Product.create(
                UUID.randomUUID().toString(),
                "Headset HyperX Cloud II",
                "Headset gamer com som surround 7.1",
                Money.ofBRL(new BigDecimal("499.00")),
                Stock.of(0) // Produto sem estoque
            );
            
            productRepository.saveAll(List.of(product1, product2, product3, product4, product5, product6));
            
            log.info("✅ Dados de exemplo carregados: {} produtos", productRepository.count());
            log.info("   - {} com estoque disponível", productRepository.findByStockAvailableGreaterThan(0).size());
            log.info("   - {} sem estoque", productRepository.count() - productRepository.findByStockAvailableGreaterThan(0).size());
        } else {
            log.info("Dados de produtos já existem no banco. Carregamento ignorado.");
        }
    }
}
