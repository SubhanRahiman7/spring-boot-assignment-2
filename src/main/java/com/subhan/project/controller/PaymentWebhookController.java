package com.subhan.project.controller;

import com.subhan.project.dto.PaymentWebhookRequest;
import com.subhan.project.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

    private final PaymentService paymentService;

    public PaymentWebhookController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/payment")
    public ResponseEntity<Map<String, String>> handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        paymentService.handleWebhook(request);
        Map<String, String> body = new HashMap<>();
        body.put("message", "Webhook processed");
        return ResponseEntity.ok(body);
    }
}

