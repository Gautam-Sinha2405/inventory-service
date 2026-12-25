
package com.training.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.training.demo.dto.StockReservationRequestDto;
import com.training.demo.dto.StockReservationResponseDto;
import com.training.demo.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventory/reservations")
public class StockReservationController {

    private final ProductService productService;

    public StockReservationController(ProductService productService) {
        this.productService = productService;
    }

    // Reserve stock for an order
    @PostMapping
    public ResponseEntity<StockReservationResponseDto> reserveStock(
            @Valid @RequestBody StockReservationRequestDto request) {

        StockReservationResponseDto response =
                productService.reserveStock(request);

        return ResponseEntity.ok(response);
    }

    // Confirm reservation
    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<StockReservationResponseDto> confirmReservation(
            @PathVariable Long orderId) {

        StockReservationResponseDto response =
                productService.confirmReservation(orderId);

        return ResponseEntity.ok(response);
    }

    // Release reservation during Saga compensation
    @PostMapping("/{orderId}/release")
    public ResponseEntity<StockReservationResponseDto> releaseReservation(
            @PathVariable Long orderId) {

        StockReservationResponseDto response =
                productService.releaseReservation(orderId);

        return ResponseEntity.ok(response);
    }
}
