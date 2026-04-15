package com.aarah.backend.order.dto;

import com.aarah.backend.order.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for admin order status update.
 */
public class OrderStatusPatchRequest {

    @NotNull
    private OrderStatus status;

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
