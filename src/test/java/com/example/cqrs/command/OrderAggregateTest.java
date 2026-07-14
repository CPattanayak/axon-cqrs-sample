package com.example.cqrs.command;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderAggregateTest {

    private FixtureConfiguration<OrderAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(OrderAggregate.class);
    }

    @Test
    void createOrder_producesOrderCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("order-1", "Widget", 3))
                .expectEvents(new OrderCreatedEvent("order-1", "Widget", 3, "CREATED"));
    }

    @Test
    void createOrder_withInvalidQuantity_isRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("order-1", "Widget", 0))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void confirmOrder_afterCreation_producesOrderConfirmedEvent() {
        fixture.given(new OrderCreatedEvent("order-1", "Widget", 3, "CREATED"))
                .when(new ConfirmOrderCommand("order-1"))
                .expectEvents(new OrderConfirmedEvent("order-1"));
    }

    @Test
    void shipOrder_beforeConfirmation_isRejected() {
        fixture.given(new OrderCreatedEvent("order-1", "Widget", 3, "CREATED"))
                .when(new ShipOrderCommand("order-1"))
                .expectException(IllegalStateException.class);
    }

    @Test
    void shipOrder_afterConfirmation_producesOrderShippedEvent() {
        fixture.given(
                        new OrderCreatedEvent("order-1", "Widget", 3, "CREATED"),
                        new OrderConfirmedEvent("order-1"))
                .when(new ShipOrderCommand("order-1"))
                .expectEvents(new OrderShippedEvent("order-1"));
    }
}
