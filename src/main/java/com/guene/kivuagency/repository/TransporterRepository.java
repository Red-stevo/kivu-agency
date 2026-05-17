package com.guene.kivuagency.repository;

import com.guene.kivuagency.entity.Transporter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TransporterRepository extends JpaRepository<Transporter, Long> {

    List<Transporter> findByActiveTrueOrderById();

    Optional<Transporter> findByPhoneNumber(String phoneNumber);
}
