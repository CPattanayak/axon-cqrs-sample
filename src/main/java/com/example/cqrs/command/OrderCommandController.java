package com.example.cqrs.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/orders")
public class OrderCommandController {

    private final CommandGateway commandGateway;

    public OrderCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public CompletableFuture<ResponseEntity<String>> createOrder(@RequestBody CreateOrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        return commandGateway
                .send(new CreateOrderCommand(orderId, request.getProduct(), request.getQuantity()))
                .thenApply(result -> ResponseEntity.ok(orderId));
    }

    @PostMapping("/{orderId}/confirm")
    public CompletableFuture<ResponseEntity<Void>> confirmOrder(@PathVariable String orderId) {
        return commandGateway
                .send(new ConfirmOrderCommand(orderId))
                .thenApply(result -> ResponseEntity.ok().build());
    }

    @PostMapping("/{orderId}/ship")
    public CompletableFuture<ResponseEntity<Void>> shipOrder(@PathVariable String orderId) {
        return commandGateway
                .send(new ShipOrderCommand(orderId))
                .thenApply(result -> ResponseEntity.ok().build());
    }

    public static class CreateOrderRequest {

        @NotBlank
        private String product;

        @Min(1)
        private int quantity;

        public String getProduct() {
            return product;
        }

        public void setProduct(String product) {
            this.product = product;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }
}
