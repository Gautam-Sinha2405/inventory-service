
package com.training.demo.entity.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.training.demo.entity.StockReservationItem;

public interface StockReservationItemRepository
        extends JpaRepository<StockReservationItem, Long> {

    List<StockReservationItem> findByReservation_Id(Long reservationId);
}
