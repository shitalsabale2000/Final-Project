package com.eagritrade.repository;

import com.eagritrade.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByFarmer_UserId(Long farmerId);
    List<Product> findByIsAvailableTrue();
}
