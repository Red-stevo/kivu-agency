package com.guene.kivuagency.repository;

import com.guene.kivuagency.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByDeliveryRequestId(Long deliveryRequestId);
}
