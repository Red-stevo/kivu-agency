package com.guene.kivuagency.service;

import com.guene.kivuagency.entity.*;
import com.guene.kivuagency.enums.DeliveryRequestStatus;
import com.guene.kivuagency.enums.VehicleType;
import com.guene.kivuagency.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransporterService {

    private final TransporterRepository transporterRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;

    public Transporter createTransporter(String name, String phoneNumber, VehicleType type, double capacity) {
        Transporter t = Transporter.builder()
                .name(name)
                .phoneNumber(phoneNumber)
                .vehicleType(type)
                .capacityKg(capacity)
                .active(true)
                .build();
        return transporterRepository.save(t);
    }

    public Transporter updateTransporter(Long id, String name, String phoneNumber,
                                         VehicleType type, double capacity, boolean active) {
        Transporter t = transporterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transporter not found"));
        t.setName(name);
        t.setPhoneNumber(phoneNumber);
        t.setVehicleType(type);
        t.setCapacityKg(capacity);
        t.setActive(active);
        return transporterRepository.save(t);
    }

    public void deleteTransporter(Long id) {
        transporterRepository.deleteById(id);
    }

    public List<Transporter> getAllActiveTransporters() {
        return transporterRepository.findByActiveTrueOrderById();
    }


    @Transactional
    public void assignDelivery(DeliveryRequest delivery) {
        List<Transporter> activeTransporters = transporterRepository.findByActiveTrueOrderById();
        if (activeTransporters.isEmpty()) {
            throw new IllegalStateException("No active transporters available");
        }

        DeliveryRequest lastAssigned = deliveryRequestRepository
                .findTopByTransporterIsNotNullOrderByUpdatedAtDesc();
        int startIndex = 0;
        if (lastAssigned != null && lastAssigned.getTransporter() != null) {
            Long lastTransporterId = lastAssigned.getTransporter().getId();
            for (int i = 0; i < activeTransporters.size(); i++) {
                if (activeTransporters.get(i).getId().equals(lastTransporterId)) {
                    startIndex = (i + 1) % activeTransporters.size(); // start from the next one
                    break;
                }
            }
        }

        Transporter selected = null;
        for (int i = 0; i < activeTransporters.size(); i++) {
            int idx = (startIndex + i) % activeTransporters.size();
            Transporter candidate = activeTransporters.get(idx);
            if (candidate.getCapacityKg() >= delivery.getEstimatedWeight()) {
                selected = candidate;
                break;
            }
        }

        if (selected == null) {
            throw new IllegalStateException("No transporter with sufficient capacity for this delivery");
        }

        delivery.setTransporter(selected);
        delivery.setStatus(DeliveryRequestStatus.ASSIGNED);
        deliveryRequestRepository.save(delivery);
    }
}