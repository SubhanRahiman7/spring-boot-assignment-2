package com.subhan.project.controller;

import com.subhan.project.dto.CreateOrderRequest;
import com.subhan.project.model.Order;
import com.subhan.project.model.OrderItem;
import com.subhan.project.model.Payment;
import com.subhan.project.repository.OrderItemRepository;
import com.subhan.project.repository.PaymentRepository;
import com.subhan.project.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;

    public OrderController(OrderService orderService,
                           OrderItemRepository orderItemRepository,
                           PaymentRepository paymentRepository) {
        this.orderService = orderService;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
    }

    @PostMapping
    public Order createOrder(@RequestBody CreateOrderRequest request) {
        return orderService.createOrderFromCart(request);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrder(@PathVariable String orderId) {
        return orderService.getOrderById(orderId)
                .map(order -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("id", order.getId());
                    body.put("userId", order.getUserId());
                    body.put("totalAmount", order.getTotalAmount());
                    body.put("status", order.getStatus());
                    body.put("createdAt", order.getCreatedAt());

                    List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);
                    body.put("items", orderItems);

                    Payment payment = paymentRepository.findByOrderId(orderId);
                    body.put("payment", payment);

                    return ResponseEntity.ok(body);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}

