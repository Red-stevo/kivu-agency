package com.guene.kivuagency.service.delivery;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.entity.DeliveryRequest;
import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.repository.LocationRepository;
import com.guene.kivuagency.service.DeliveryCostService;
import com.guene.kivuagency.service.DeliveryService;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import com.guene.kivuagency.service.TransporterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;

@Component
@RequiredArgsConstructor
public class DlvrConfirmHandler implements UssdStepHandler {

    private final LocationRepository locationRepository;
    private final DeliveryCostService costService;
    private final DeliveryService deliveryService;
    private final TransporterService transporterService;

    @Override
    public String getStepName() {
        return "DLVR_CONFIRM";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return buildConfirmationScreen(session);
        }

        if (lastInput.isEmpty()) {
            return buildConfirmationScreen(session);
        }

        int choice;
        try {
            choice = Integer.parseInt(lastInput);
        } catch (NumberFormatException e) {
            return "CON Invalid choice.\n" + buildConfirmationScreen(session);
        }

        if (choice == 1) {
            return handleConfirm(session);
        } else if (choice == 2) {
            return handleCancel(session);
        } else if (choice == 0) {
            return handleBack(session);
        }

        return "CON Invalid choice.\n" + buildConfirmationScreen(session);
    }

    @Override
    public String onBack(UssdSession session) {
        session.setDescription(null);
        session.setShowMenu(true);
        session.setStep("DLVR_DESCRIPTION");
        return "";
    }

    private String buildConfirmationScreen(UssdSession session) {
        Location pickup = locationRepository.findById(session.getPickupLocationId()).orElse(null);
        Location delivery = locationRepository.findById(session.getDeliveryLocationId()).orElse(null);
        String pickupPath = buildFullPath(pickup);
        String deliveryPath = buildFullPath(delivery);

        double weight = session.getEstimatedWeight();
        String description = session.getDescription();

        double cost = costService.calculateCost(session.getPickupLocationId(),
                session.getDeliveryLocationId(),
                weight);

        session.setCalculatedCost(cost);

        return String.format(
                "CON Confirm Delivery\nPickup: %s\nDelivery: %s\nWeight: %.1f kg\nDesc: %s\nCost: %.0f KSH\n1. Confirm\n2. Cancel\n0. Back",
                pickupPath, deliveryPath, weight, description, cost
        );
    }

    private String handleConfirm(UssdSession session) {
        try {
            DeliveryRequest delivery = deliveryService.createDeliveryRequest(
                    session.getUserId(),
                    session.getPickupLocationId(),
                    session.getDeliveryLocationId(),
                    session.getEstimatedWeight(),
                    session.getDescription(),
                    session.getCalculatedCost()
            );


            //Payment payment = mpesaStkPushService.initiateStkPush(delivery, session.getPhoneNumber());
            transporterService.assignDelivery(delivery);

            return "END Your delivery request has been received. A payment prompt will be sent to your phone. Tracking: " + delivery.getTrackingCode();
        } catch (Exception e) {
            return "END An error occurred while placing your request. Please try again later.";
        }
    }

    private String handleCancel(UssdSession session) {
        return "END Delivery request cancelled.";
    }

    private String handleBack(UssdSession session) {
        session.setCalculatedCost(null);
        session.setShowMenu(true);
        session.setStep("DLVR_DESCRIPTION");
        return "";
    }

    private String buildFullPath(Location loc) {
        if (loc == null) return "Unknown";
        Deque<String> parts = new ArrayDeque<>();
        Location current = loc;
        while (current != null) {
            parts.addFirst(current.getName());
            current = current.getParent();
        }
        return String.join("-", parts);
    }
}