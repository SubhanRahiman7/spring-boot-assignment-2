package com.subhan.project.repository;

import com.subhan.project.model.Payment;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PaymentRepository extends MongoRepository<Payment, String> {

    Payment findByOrderId(String orderId);
}

