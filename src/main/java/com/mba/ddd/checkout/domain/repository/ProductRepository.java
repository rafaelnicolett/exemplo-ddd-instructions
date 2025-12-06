package com.mba.ddd.checkout.domain.repository;

import com.mba.ddd.checkout.domain.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    
    Optional<Product> findByName(String name);
    
    List<Product> findByStockAvailableGreaterThan(int minStock);
}
