package com.example.cqrs.query;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/orders")
public class OrderQueryController {

    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/{orderId}")
    public CompletableFuture<OrderView> getOrder(@PathVariable String orderId) {
        return queryGateway.query(new FindOrderQuery(orderId), ResponseTypes.instanceOf(OrderView.class));
    }

    @GetMapping
    public CompletableFuture<List<OrderView>> getAllOrders() {
        return queryGateway.query(new FindAllOrdersQuery(), ResponseTypes.multipleInstancesOf(OrderView.class));
    }
}
