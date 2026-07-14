package com.example.cqrs.query;

import com.example.cqrs.command.OrderConfirmedEvent;
import com.example.cqrs.command.OrderCreatedEvent;
import com.example.cqrs.command.OrderShippedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Event-driven projection: consumes domain events replicated from the Axon
 * Server event store and maintains a denormalized read model in MongoDB.
 * Tracking tokens for this processing group are persisted in MySQL via the
 * JPA token store configured in {@link com.example.cqrs.config.AxonConfig}.
 */
@Component
@ProcessingGroup("order-projection")
public class OrderProjection {

    private final OrderViewRepository repository;

    public OrderProjection(OrderViewRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        repository.save(new OrderView(
                event.getOrderId(),
                event.getProduct(),
                event.getQuantity(),
                event.getStatus()
        ));
    }

    @EventHandler
    public void on(OrderConfirmedEvent event) {
        repository.findById(event.getOrderId()).ifPresent(view -> {
            view.setStatus("CONFIRMED");
            repository.save(view);
        });
    }

    @EventHandler
    public void on(OrderShippedEvent event) {
        repository.findById(event.getOrderId()).ifPresent(view -> {
            view.setStatus("SHIPPED");
            repository.save(view);
        });
    }

    @QueryHandler
    public OrderView handle(FindOrderQuery query) {
        return repository.findById(query.getOrderId()).orElse(null);
    }

    @QueryHandler
    public List<OrderView> handle(FindAllOrdersQuery query) {
        return repository.findAll();
    }
}
