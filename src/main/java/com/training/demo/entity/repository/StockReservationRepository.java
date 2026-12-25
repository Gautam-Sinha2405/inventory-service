
package com.training.demo.entity.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.training.demo.entity.StockReservation;

public interface StockReservationRepository
        extends JpaRepository<StockReservation, Long> {

    Optional<StockReservation> findByOrderId(Long orderId);
}
