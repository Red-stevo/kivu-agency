package com.guene.kivuagency.service;

import com.guene.kivuagency.entity.*;
import com.guene.kivuagency.enums.DeliveryRequestStatus;
import com.guene.kivuagency.enums.VehicleType;
import com.guene.kivuagency.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final DeliveryRequestRepository deliveryRepository;
    private final TransporterRepository transporterRepository;
    private final LocationRepository locationRepository;


    /** Deliveries per day for the last 30 days */
    public Map<LocalDate, Long> deliveriesPerDayLast30Days() {
        LocalDateTime start = LocalDate.now().minusDays(30).atStartOfDay();
        List<Object[]> rows = deliveryRepository.countByCreatedAtDateAfter(start);
        Map<LocalDate, Long> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            LocalDate date = ((java.sql.Date) row[0]).toLocalDate();
            Long count = (Long) row[1];
            result.put(date, count);
        }
        return result;
    }

    /** Status distribution counts */
    public Map<DeliveryRequestStatus, Long> statusDistribution() {
        List<Object[]> rows = deliveryRepository.countByStatus();
        Map<DeliveryRequestStatus, Long> map = new EnumMap<>(DeliveryRequestStatus.class);
        for (Object[] row : rows) {
            map.put((DeliveryRequestStatus) row[0], (Long) row[1]);
        }
        return map;
    }

    /** Total revenue (sum of cost) by vehicle type */
    public Map<VehicleType, Double> revenueByVehicleType() {
        List<Object[]> rows = deliveryRepository.sumCostByTransporterVehicleType();
        Map<VehicleType, Double> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            VehicleType type = (VehicleType) row[0];
            Double sum = (Double) row[1];
            map.put(type, sum != null ? sum : 0.0);
        }
        return map;
    }

    /** Top 10 transporters by number of deliveries completed */
    public Map<String, Long> topTransporters() {
        List<Object[]> rows = deliveryRepository.countDeliveriesByTransporter();
        Map<String, Long> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            String name = (String) row[0];
            Long count = (Long) row[1];
            map.put(name, count);
        }
        return map;
    }

    /** Generate CSV report data */
    public String generateCsvReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("Date,TotalDeliveries,Status,RevenueVehicleType,Revenue,TopTransporter,Deliveries\n");

        Map<LocalDate, Long> daily = deliveriesPerDayLast30Days();
        Map<DeliveryRequestStatus, Long> statuses = statusDistribution();
        Map<VehicleType, Double> revenue = revenueByVehicleType();
        Map<String, Long> transporters = topTransporters();

        for (Map.Entry<LocalDate, Long> entry : daily.entrySet()) {
            sb.append(entry.getKey()).append(",").append(entry.getValue()).append(",,");
        }
        sb.append("\n");
        for (Map.Entry<DeliveryRequestStatus, Long> entry : statuses.entrySet()) {
            sb.append(",,,").append(entry.getKey().getDisplayName()).append(",").append(entry.getValue()).append("\n");
        }
        for (Map.Entry<VehicleType, Double> entry : revenue.entrySet()) {
            sb.append(",,,").append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
        }
        for (Map.Entry<String, Long> entry : transporters.entrySet()) {
            sb.append(",,,,,").append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }
}