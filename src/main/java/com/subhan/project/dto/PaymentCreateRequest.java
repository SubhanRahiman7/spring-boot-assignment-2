package com.subhan.project.dto;


public class PaymentCreateRequest {

    private String orderId;
    private Double amount;

    public PaymentCreateRequest() {
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }
}

