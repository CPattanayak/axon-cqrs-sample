package com.example.cqrs.command;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * The write-model aggregate. Its events are appended to the Axon Server event
 * store; the aggregate itself is rebuilt purely by event sourcing (no direct
 * MySQL persistence of aggregate state). MySQL is used by this application for
 * Axon's own write-side infrastructure (token store / saga store) - see
 * {@link com.example.cqrs.config.AxonConfig}.
 */
@Aggregate
public class OrderAggregate {

    @AggregateIdentifier
    private String orderId;
    private String product;
    private int quantity;
    private String status;

    protected OrderAggregate() {
        // Required by Axon
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        if (command.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        AggregateLifecycle.apply(new OrderCreatedEvent(
                command.getOrderId(),
                command.getProduct(),
                command.getQuantity(),
                "CREATED"
        ));
    }

    @CommandHandler
    public void handle(ConfirmOrderCommand command) {
        if (!"CREATED".equals(status)) {
            throw new IllegalStateException("Order must be in CREATED state to be confirmed");
        }
        AggregateLifecycle.apply(new OrderConfirmedEvent(orderId));
    }

    @CommandHandler
    public void handle(ShipOrderCommand command) {
        if (!"CONFIRMED".equals(status)) {
            throw new IllegalStateException("Order must be in CONFIRMED state to be shipped");
        }
        AggregateLifecycle.apply(new OrderShippedEvent(orderId));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.orderId = event.getOrderId();
        this.product = event.getProduct();
        this.quantity = event.getQuantity();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(OrderConfirmedEvent event) {
        this.status = "CONFIRMED";
    }

    @EventSourcingHandler
    public void on(OrderShippedEvent event) {
        this.status = "SHIPPED";
    }
}
