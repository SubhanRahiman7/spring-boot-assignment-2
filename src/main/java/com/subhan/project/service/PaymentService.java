package com.subhan.project.service;

import com.subhan.project.dto.PaymentCreateRequest;
import com.subhan.project.dto.PaymentWebhookRequest;
import com.subhan.project.model.Order;
import com.subhan.project.model.Payment;
import com.subhan.project.repository.OrderRepository;
import com.subhan.project.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public PaymentService(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    public Payment createPayment(PaymentCreateRequest request) {
        Optional<Order> orderOpt = orderRepository.findById(request.getOrderId());
        if (orderOpt.isEmpty()) {
            throw new IllegalArgumentException("Order not found: " + request.getOrderId());
        }

        Order order = orderOpt.get();
        if (!"CREATED".equals(order.getStatus())) {
            throw new IllegalStateException("Order is not in CREATED state");
        }

        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setAmount(request.getAmount());
        payment.setStatus("PENDING");
        payment.setPaymentId("pay_mock_" + UUID.randomUUID());
        payment.setCreatedAt(Instant.now());

        return paymentRepository.save(payment);
    }

    public void handleWebhook(PaymentWebhookRequest request) {
        Payment payment = paymentRepository.findByOrderId(request.getOrderId());
        if (payment == null) {
            return;
        }

        Order order = orderRepository.findById(request.getOrderId()).orElse(null);
        if (order == null) {
            return;
        }

        String status = request.getStatus();
        if ("SUCCESS".equalsIgnoreCase(status)) {
            payment.setStatus("SUCCESS");
            order.setStatus("PAID");
        } else {
            payment.setStatus("FAILED");
            order.setStatus("FAILED");
        }

        paymentRepository.save(payment);
        orderRepository.save(order);
    }
}

