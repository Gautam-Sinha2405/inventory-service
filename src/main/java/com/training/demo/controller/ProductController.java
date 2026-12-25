
package com.training.demo.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.training.demo.dto.ProductRequestDto;
import com.training.demo.dto.ProductResponseDto;
import com.training.demo.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventory/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // 1. Create product
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDto createProduct(
            @Valid @RequestBody ProductRequestDto request) {

        return productService.createProduct(request);
    }

    // 2. Get all products
    @GetMapping
    public List<ProductResponseDto> getAllProducts() {

        return productService.getAllProducts();
    }

    // 3. Get product by ID
    @GetMapping("/{id}")
    public ProductResponseDto getProductById(@PathVariable UUID id) {

        return productService.getProductById(id);
    }

    // 4. Update product
    @PutMapping("/{id}")
    public ProductResponseDto updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody ProductRequestDto request) {

        return productService.updateProduct(id, request);
    }

    // 5. Delete product
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable UUID id) {

        productService.deleteProduct(id);
    }
}
