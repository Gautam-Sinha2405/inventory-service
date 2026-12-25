
package com.training.demo.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.training.demo.dto.ProductRequestDto;
import com.training.demo.dto.ProductResponseDto;
import com.training.demo.dto.StockReservationItemDto;
import com.training.demo.dto.StockReservationItemResponseDto;
import com.training.demo.dto.StockReservationRequestDto;
import com.training.demo.dto.StockReservationResponseDto;

import com.training.demo.entity.Product;
import com.training.demo.entity.StockReservation;
import com.training.demo.entity.StockReservationItem;

import com.training.demo.entity.repository.ProductRepository;
import com.training.demo.entity.repository.StockReservationRepository;
import com.training.demo.entity.repository.StockReservationItemRepository;

import com.training.demo.mapper.ProductMapper;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final StockReservationRepository stockReservationRepository;
    private final StockReservationItemRepository stockReservationItemRepository;

    public ProductService(
            ProductRepository productRepository,
            ProductMapper productMapper,
            StockReservationRepository stockReservationRepository,
            StockReservationItemRepository stockReservationItemRepository) {

        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.stockReservationRepository = stockReservationRepository;
        this.stockReservationItemRepository = stockReservationItemRepository;
    }

    // Create product
    public ProductResponseDto createProduct(ProductRequestDto request) {

        if (productRepository.existsBySku(request.getSku())) {
            throw new IllegalArgumentException("Product SKU already exists");
        }

        Product product = productMapper.toEntity(request);

        Product savedProduct = productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }

    // Get all products
    @Transactional(readOnly = true)
    public List<ProductResponseDto> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    // Get product by ID
    @Transactional(readOnly = true)
    public ProductResponseDto getProductById(UUID id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));

        return productMapper.toResponse(product);
    }

    // Update product
    public ProductResponseDto updateProduct(UUID id, ProductRequestDto request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));

        if (!product.getSku().equals(request.getSku())
                && productRepository.existsBySku(request.getSku())) {

            throw new IllegalArgumentException("Product SKU already exists");
        }

        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setAvailableQuantity(request.getAvailableQuantity());

        Product updatedProduct = productRepository.save(product);

        return productMapper.toResponse(updatedProduct);
    }

    // Delete product
    public void deleteProduct(UUID id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));

        productRepository.delete(product);
    }

    // Reserve stock for an order
    public StockReservationResponseDto reserveStock(
            StockReservationRequestDto request) {

        if (stockReservationRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new IllegalArgumentException(
                    "A reservation already exists for order: " + request.getOrderId());
        }

        List<StockReservationItemDto> requestedItems = request.getItems();

        if (requestedItems == null || requestedItems.isEmpty()) {
            throw new IllegalArgumentException("Reservation must contain at least one item");
        }

        // Validate all products before changing stock
        List<Product> products = new ArrayList<>();

        for (StockReservationItemDto item : requestedItems) {

            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Product not found: " + item.getProductId()));

            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than zero");
            }

            if (product.getAvailableQuantity() < item.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product: " + product.getName());
            }

            products.add(product);
        }

        // Create reservation
        StockReservation reservation = new StockReservation();

        reservation.setOrderId(request.getOrderId());
        reservation.setStatus("RESERVED");
        reservation.setTotalAmount(BigDecimal.ZERO);

        reservation = stockReservationRepository.save(reservation);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Reserve each product
        for (int i = 0; i < requestedItems.size(); i++) {

            StockReservationItemDto requestedItem = requestedItems.get(i);
            Product product = products.get(i);

            int quantity = requestedItem.getQuantity();

            product.setAvailableQuantity(
                    product.getAvailableQuantity() - quantity);

            product.setReservedQuantity(
                    product.getReservedQuantity() + quantity);

            productRepository.save(product);

            StockReservationItem reservationItem = new StockReservationItem();

            reservationItem.setReservation(reservation);
            reservationItem.setProduct(product);
            reservationItem.setQuantity(quantity);
            reservationItem.setUnitPrice(product.getPrice());

            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            reservationItem.setLineTotal(lineTotal);

            totalAmount = totalAmount.add(lineTotal);

            stockReservationItemRepository.save(reservationItem);
        }

        reservation.setTotalAmount(totalAmount);

        stockReservationRepository.save(reservation);

        return buildReservationResponse(reservation);
    }

    // Confirm reservation after successful order processing
    public StockReservationResponseDto confirmReservation(Long orderId) {

        StockReservation reservation = stockReservationRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Reservation not found for order: " + orderId));

        if ("CONFIRMED".equals(reservation.getStatus())) {
            return buildReservationResponse(reservation);
        }

        if (!"RESERVED".equals(reservation.getStatus())) {
            throw new IllegalStateException(
                    "Cannot confirm reservation with status: " + reservation.getStatus());
        }

        List<StockReservationItem> items =
                stockReservationItemRepository.findByReservation_Id(reservation.getId());

        for (StockReservationItem item : items) {

            Product product = item.getProduct();

            if (product.getReservedQuantity() < item.getQuantity()) {
                throw new IllegalStateException(
                        "Reserved quantity is insufficient for product: " + product.getId());
            }

            product.setReservedQuantity(
                    product.getReservedQuantity() - item.getQuantity());

            productRepository.save(product);
        }

        reservation.setStatus("CONFIRMED");

        stockReservationRepository.save(reservation);

        return buildReservationResponse(reservation);
    }

    // Release reservation during Saga compensation
    public StockReservationResponseDto releaseReservation(Long orderId) {

        StockReservation reservation = stockReservationRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Reservation not found for order: " + orderId));

        if ("RELEASED".equals(reservation.getStatus())) {
            return buildReservationResponse(reservation);
        }

        if (!"RESERVED".equals(reservation.getStatus())) {
            throw new IllegalStateException(
                    "Cannot release reservation with status: " + reservation.getStatus());
        }

        List<StockReservationItem> items =
                stockReservationItemRepository.findByReservation_Id(reservation.getId());

        for (StockReservationItem item : items) {

            Product product = item.getProduct();

            if (product.getReservedQuantity() < item.getQuantity()) {
                throw new IllegalStateException(
                        "Reserved quantity is insufficient for product: " + product.getId());
            }

            product.setReservedQuantity(
                    product.getReservedQuantity() - item.getQuantity());

            product.setAvailableQuantity(
                    product.getAvailableQuantity() + item.getQuantity());

            productRepository.save(product);
        }

        reservation.setStatus("RELEASED");

        stockReservationRepository.save(reservation);

        return buildReservationResponse(reservation);
    }

    // Build reservation response
    private StockReservationResponseDto buildReservationResponse(
            StockReservation reservation) {

        List<StockReservationItem> reservationItems =
                stockReservationItemRepository.findByReservation_Id(reservation.getId());

        List<StockReservationItemResponseDto> responseItems =
                reservationItems.stream()
                        .map(item -> StockReservationItemResponseDto.builder()
                                .productId(item.getProduct().getId())
                                .sku(item.getProduct().getSku())
                                .productName(item.getProduct().getName())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice())
                                .lineTotal(item.getLineTotal())
                                .build())
                        .toList();

        return StockReservationResponseDto.builder()
                .reservationId(reservation.getId())
                .orderId(reservation.getOrderId())
                .status(reservation.getStatus())
                .items(responseItems)
                .totalAmount(reservation.getTotalAmount())
                .createdAt(reservation.getCreatedAt())
                .build();
    }
}
