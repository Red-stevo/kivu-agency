package com.guene.kivuagency.repository;

import com.guene.kivuagency.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByCheckoutRequestId(String checkoutRequestId);
}