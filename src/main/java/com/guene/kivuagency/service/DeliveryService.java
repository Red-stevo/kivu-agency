package com.guene.kivuagency.service;

import com.guene.kivuagency.dto.DeliveryAdminDTO;
import com.guene.kivuagency.entity.*;
import com.guene.kivuagency.enums.DeliveryRequestStatus;
import com.guene.kivuagency.enums.LocationType;
import com.guene.kivuagency.enums.SavedLocationType;
import com.guene.kivuagency.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final UserSavedLocationRepository savedLocationRepository;

    @Transactional
    public DeliveryRequest createDeliveryRequest(Long userId, Long pickupLocationId, Long deliveryLocationId,
                                                 double weight, String description, double cost) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Location pickup = locationRepository.findById(pickupLocationId)
                .orElseThrow(() -> new IllegalArgumentException("Pickup location not found"));
        Location delivery = locationRepository.findById(deliveryLocationId)
                .orElseThrow(() -> new IllegalArgumentException("Delivery location not found"));


        DeliveryRequest request = DeliveryRequest.builder()
                .user(user)
                .pickupLocation(pickup)
                .deliveryLocation(delivery)
                .estimatedWeight(weight)
                .description(description)
                .cost(cost)
                .status(DeliveryRequestStatus.PENDING_PAYMENT)
                .trackingCode(generateTrackingCode())
                .build();

        request = deliveryRequestRepository.save(request);


        saveUserLocation(user, pickup, SavedLocationType.PICKUP);
        saveUserLocation(user, delivery, SavedLocationType.DELIVERY);

        return request;
    }


    private void saveUserLocation(UserEntity user, Location location, SavedLocationType type) {
        if (location.getType() != LocationType.QUARTER) return;
        String label = buildFullPath(location);

        UserSavedLocation saved = savedLocationRepository
                .findByUserEntityAndLocationAndType(user, location, type)
                .orElse(new UserSavedLocation());
        saved.setUserEntity(user);
        saved.setLocation(location);
        saved.setType(type);
        saved.setLabel(label);
        saved.setLastUsed(LocalDateTime.now());
        savedLocationRepository.save(saved);
    }

    private String buildFullPath(Location loc) {
        StringBuilder path = new StringBuilder();
        Location current = loc;
        while (current != null) {
            path.insert(0, current.getName());
            current = current.getParent();
            if (current != null) {
                path.insert(0, " - ");
            }
        }
        return path.toString();
    }

    private String generateTrackingCode() {
        String uuidPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "KIV-" + uuidPart;
    }

    public List<DeliveryAdminDTO> getAdminDeliveries() {
        List<DeliveryRequest> list = deliveryRequestRepository.findAllWithDetails();
        return list.stream()
                .map(d -> new DeliveryAdminDTO(
                        d.getId(),
                        d.getUser().getFullName(),
                        d.getUser().getPhoneNumber(),
                        DeliveryAdminDTO.buildPath(d.getPickupLocation()),
                        DeliveryAdminDTO.buildPath(d.getDeliveryLocation()),
                        d.getEstimatedWeight(),
                        d.getCost(),
                        d.getStatus(),
                        d.getTransporter() != null ? d.getTransporter().getName() : null
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public DeliveryRequest updateStatus(Long deliveryId, String newStatus) {

        DeliveryRequest delivery = deliveryRequestRepository.findById(deliveryId)
                .orElseThrow(() -> new IllegalArgumentException("Delivery not found"));

        DeliveryRequestStatus status = DeliveryRequestStatus.valueOf(newStatus.toUpperCase());

        delivery.setStatus(status);
        return deliveryRequestRepository.save(delivery);
    }


}