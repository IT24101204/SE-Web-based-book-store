package org.example.bookretail.repository;

import org.example.bookretail.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByUserEmailOrderByCreatedAtDesc(String userEmail);
    List<Payment> findByOrderId(Long orderId);
}





