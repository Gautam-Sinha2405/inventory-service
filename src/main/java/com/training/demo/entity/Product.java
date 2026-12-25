package com.training.demo.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {
	
	 	@Id
	    @GeneratedValue(strategy = GenerationType.UUID)
	    private UUID id;

	    @Column(nullable = false, unique = true)
	    private String sku;

	    @Column(nullable = false)
	    private String name;

	    @Column(nullable = false, precision = 12, scale = 2)
	    private BigDecimal price;

	    @Column(nullable = false)
	    private Integer availableQuantity = 0;

	    @Column(nullable = false)
	    private Integer reservedQuantity = 0;

	    public Product() {
	    }

	    public UUID getId() {
	        return id;
	    }

	    public String getSku() {
	        return sku;
	    }

	    public void setSku(String sku) {
	        this.sku = sku;
	    }

	    public String getName() {
	        return name;
	    }

	    public void setName(String name) {
	        this.name = name;
	    }

	    public BigDecimal getPrice() {
	        return price;
	    }

	    public void setPrice(BigDecimal price) {
	        this.price = price;
	    }

	    public Integer getAvailableQuantity() {
	        return availableQuantity;
	    }

	    public void setAvailableQuantity(Integer availableQuantity) {
	        this.availableQuantity = availableQuantity;
	    }

	    public Integer getReservedQuantity() {
	        return reservedQuantity;
	    }

	    public void setReservedQuantity(Integer reservedQuantity) {
	        this.reservedQuantity = reservedQuantity;
	    }

}
