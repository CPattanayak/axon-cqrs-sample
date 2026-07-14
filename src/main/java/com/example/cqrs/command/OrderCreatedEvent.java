package com.example.cqrs.command;

import java.util.Objects;

public class OrderCreatedEvent {

    private final String orderId;
    private final String product;
    private final int quantity;
    private final String status;

    public OrderCreatedEvent(String orderId, String product, int quantity, String status) {
        this.orderId = orderId;
        this.product = product;
        this.quantity = quantity;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderCreatedEvent)) return false;
        OrderCreatedEvent that = (OrderCreatedEvent) o;
        return quantity == that.quantity
                && Objects.equals(orderId, that.orderId)
                && Objects.equals(product, that.product)
                && Objects.equals(status, that.status);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, product, quantity, status);
    }

    @Override
    public String toString() {
        return "OrderCreatedEvent{orderId='" + orderId + "', product='" + product
                + "', quantity=" + quantity + ", status='" + status + "'}";
    }
}
