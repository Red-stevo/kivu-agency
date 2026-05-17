package com.guene.kivuagency.repository;

import com.guene.kivuagency.entity.DeliveryRequest;
import com.guene.kivuagency.enums.DeliveryRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DeliveryRequestRepository extends JpaRepository<DeliveryRequest, Long> {

    Optional<DeliveryRequest> findByTrackingCode(String trackingCode);

    DeliveryRequest findTopByTransporterIsNotNullOrderByUpdatedAtDesc();


    @Query("""
        SELECT d FROM DeliveryRequest d
        JOIN FETCH d.user
        JOIN FETCH d.pickupLocation pl
        JOIN FETCH pl.parent plc
        JOIN FETCH plc.parent plp
        JOIN FETCH d.deliveryLocation dl
        JOIN FETCH dl.parent dlc
        JOIN FETCH dlc.parent dlp
        LEFT JOIN FETCH d.transporter
        ORDER BY d.createdAt DESC
    """)
    List<DeliveryRequest> findAllWithDetails();

    @Query("SELECT d FROM DeliveryRequest d " +
            "LEFT JOIN FETCH d.pickupLocation pl " +
            "LEFT JOIN FETCH pl.parent " +
            "LEFT JOIN FETCH d.deliveryLocation dl " +
            "LEFT JOIN FETCH dl.parent " +
            "LEFT JOIN FETCH d.transporter " +
            "WHERE d.trackingCode = :code")
    Optional<DeliveryRequest> findByTrackingCodeWithDetails(@Param("code") String trackingCode);

    @Query("SELECT d FROM DeliveryRequest d " +
            "JOIN FETCH d.pickupLocation pl " +
            "JOIN FETCH pl.parent plc " +
            "JOIN FETCH plc.parent " +
            "JOIN FETCH d.deliveryLocation dl " +
            "JOIN FETCH dl.parent dlc " +
            "JOIN FETCH dlc.parent " +
            "WHERE d.transporter.id = :transporterId AND d.status NOT IN :statuses " +
            "ORDER BY d.createdAt ASC")
    List<DeliveryRequest> findByTransporterIdAndStatusNotIn(@Param("transporterId") Long transporterId,
                                                            @Param("statuses") List<DeliveryRequestStatus> statuses);

    @Query("SELECT DATE(d.createdAt), COUNT(d) FROM DeliveryRequest d WHERE d.createdAt >= :start GROUP BY DATE(d.createdAt) ORDER BY DATE(d.createdAt)")
    List<Object[]> countByCreatedAtDateAfter(@Param("start") LocalDateTime start);

    @Query("SELECT d.status, COUNT(d) FROM DeliveryRequest d GROUP BY d.status")
    List<Object[]> countByStatus();

    @Query("SELECT t.vehicleType, SUM(d.cost) FROM DeliveryRequest d JOIN d.transporter t GROUP BY t.vehicleType")
    List<Object[]> sumCostByTransporterVehicleType();

    @Query("SELECT t.name, COUNT(d) FROM DeliveryRequest d JOIN d.transporter t GROUP BY t.name ORDER BY COUNT(d) DESC")
    List<Object[]> countDeliveriesByTransporter();

}