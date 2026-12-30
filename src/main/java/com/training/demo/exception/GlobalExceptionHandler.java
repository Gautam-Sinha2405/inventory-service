
package com.training.demo.exception;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handle invalid product details
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.badRequest().body(errors);
    }

    // Handle product not found and other illegal arguments
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(
            IllegalArgumentException ex) {

        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());

        return ResponseEntity.badRequest().body(error);
    }
    
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductNotFound(
            ProductNotFoundException ex,
            HttpServletRequest request) {

        log.warn("Product not found: {}", ex.getMessage());

        Map<String, Object> error = new HashMap<>();

        error.put("timestamp", Instant.now());
        error.put("status", HttpStatus.NOT_FOUND.value());
        error.put("error", HttpStatus.NOT_FOUND.getReasonPhrase());
        error.put("errorCode", "PRODUCT_NOT_FOUND");
        error.put("message", ex.getMessage());
        error.put("path", request.getRequestURI());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    

	@ExceptionHandler(InsufficientStockException.class)
	public ResponseEntity<Map<String, Object>> handleInsufficientStock(
	        InsufficientStockException ex,
	        HttpServletRequest request) {
	
	    log.warn("Insufficient stock: {}", ex.getMessage());
	
	    Map<String, Object> error = new HashMap<>();
	
	    error.put("timestamp", Instant.now());
	    error.put("status", HttpStatus.CONFLICT.value());
	    error.put("error", HttpStatus.CONFLICT.getReasonPhrase());
	    error.put("errorCode", "INSUFFICIENT_STOCK");
	    error.put("message", ex.getMessage());
	    error.put("path", request.getRequestURI());
	
	    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
	}


    // Handle unexpected errors
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, String>> handleGeneralException(
	        Exception ex) {

	    log.error("Unexpected error occurred", ex);

	    Map<String, String> error = new HashMap<>();
	    error.put("message", "An unexpected error occurred");

	    return ResponseEntity.internalServerError().body(error);
	}
}
