package com.example.cqrs.query;

public class FindOrderQuery {

    private String orderId;

    public FindOrderQuery() {
        // required by Jackson
    }

    public FindOrderQuery(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}
