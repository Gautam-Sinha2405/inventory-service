
package com.training.demo.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

public class StockReservationRequestDto {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotEmpty(message = "At least one item is required")
    @Valid
    private List<StockReservationItemDto> items;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public List<StockReservationItemDto> getItems() {
        return items;
    }

    public void setItems(List<StockReservationItemDto> items) {
        this.items = items;
    }
}
