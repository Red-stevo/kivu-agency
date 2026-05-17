package com.guene.kivuagency.service.tracking;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.entity.DeliveryRequest;
import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.repository.DeliveryRequestRepository;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DlvrTrackHandler implements UssdStepHandler {

    private final DeliveryRequestRepository deliveryRequestRepository;

    @Override
    public String getStepName() {
        return "TRACK_REQUEST";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {

        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return "CON Enter your tracking code:\n0. Back";
        }


        if (lastInput.isEmpty()) {
            return "CON Enter your tracking code:\n0. Back";
        }


        if ("0".equals(lastInput)) {
            session.setShowMenu(true);
            session.setStep("MAIN_MENU");
            return "";
        }

        String trackingCode = lastInput.trim().toUpperCase();
        Optional<DeliveryRequest> opt = deliveryRequestRepository.findByTrackingCode(trackingCode);

        if (opt.isEmpty()) {
            return "CON Tracking code not found. Please check and try again:\n0. Back";
        }

        DeliveryRequest delivery = opt.get();
        String status = delivery.getStatus().getDisplayName();
        String pickup = buildShortLocation(delivery.getPickupLocation());
        String dropoff = buildShortLocation(delivery.getDeliveryLocation());
        String weight = delivery.getEstimatedWeight() + " kg";
        String cost = String.format("%.0f RWF", delivery.getCost());
        String transporter = delivery.getTransporter() != null
                ? delivery.getTransporter().getName() + " (" + delivery.getTransporter().getVehicleType() + ")"
                : "Not yet assigned";

        return String.format(
                "END Tracking: %s\nStatus: %s\nFrom: %s\nTo: %s\nWeight: %s\nCost: %s\nTransporter: %s",
                delivery.getTrackingCode(), status, pickup, dropoff, weight, cost, transporter
        );
    }

    @Override
    public String onBack(UssdSession session) {
        session.setShowMenu(true);
        session.setStep("MAIN_MENU");
        return "";
    }

    private String buildShortLocation(Location loc) {
        if (loc == null) return "Unknown";
        String quarter = loc.getName();
        String commune = loc.getParent() != null ? loc.getParent().getName() : "";
        return quarter + (commune.isEmpty() ? "" : ", " + commune);
    }
}
