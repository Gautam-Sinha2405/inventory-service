package com.training.demo.entity.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.training.demo.entity.Product;

public interface ProductRepository extends JpaRepository<Product, UUID>{
	

    boolean existsBySku(String sku);

}
