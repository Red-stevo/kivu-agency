package com.guene.kivuagency.service.transporter;


import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.entity.DeliveryRequest;
import com.guene.kivuagency.enums.DeliveryRequestStatus;
import com.guene.kivuagency.repository.DeliveryRequestRepository;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransporterUpdateStatusHandler implements UssdStepHandler {

    private final DeliveryRequestRepository deliveryRequestRepository;

    @Override
    public String getStepName() {
        return "TRANSPORTER_UPDATE_STATUS";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return buildStatusMenu(session);
        }

        DeliveryRequest delivery = getDelivery(session);
        if (delivery == null) {
            return "END Delivery not found.";
        }

        if ("0".equals(lastInput)) {
            session.setShowMenu(true);
            session.setStep("TRANSPORTER_MAIN_MENU");
            return "";
        }

        int choice;
        try {
            choice = Integer.parseInt(lastInput);
        } catch (NumberFormatException e) {
            return "CON Invalid choice.\n" + buildStatusMenu(session);
        }

        DeliveryRequestStatus newStatus = null;
        switch (delivery.getStatus()) {
            case ASSIGNED:
                if (choice == 1) newStatus = DeliveryRequestStatus.IN_PROGRESS;
                else if (choice == 2) newStatus = DeliveryRequestStatus.CANCELLED;
                break;
            case IN_PROGRESS:
                if (choice == 1) newStatus = DeliveryRequestStatus.DELIVERED;
                else if (choice == 2) newStatus = DeliveryRequestStatus.CANCELLED;
                break;
            default:
                return "CON This delivery cannot be updated.\n0. Back";
        }

        if (newStatus != null) {
            delivery.setStatus(newStatus);
            deliveryRequestRepository.save(delivery);
            // Clear temporary data
            session.setTempDeliveryId(null);
            session.setShowMenu(true);
            session.setStep("TRANSPORTER_MAIN_MENU");
            return "";
        } else {
            return "CON Invalid choice.\n" + buildStatusMenu(session);
        }
    }

    @Override
    public String onBack(UssdSession session) {
        session.setShowMenu(true);
        session.setStep("TRANSPORTER_MAIN_MENU");
        return "";
    }

    private String buildStatusMenu(UssdSession session) {
        DeliveryRequest delivery = getDelivery(session);
        if (delivery == null) return "END Delivery not found.";

        StringBuilder sb = new StringBuilder("CON Delivery ")
                .append(delivery.getTrackingCode()).append("\n")
                .append("Current Status: ").append(delivery.getStatus().getDisplayName()).append("\n")
                .append("Select new status:\n");

        switch (delivery.getStatus()) {
            case ASSIGNED:
                sb.append("1. Start Delivery\n");
                sb.append("2. Cancel\n");
                break;
            case IN_PROGRESS:
                sb.append("1. Mark as Delivered\n");
                sb.append("2. Cancel\n");
                break;
            default:
                return "END No actions available for this delivery.";
        }
        sb.append("0. Back");
        return sb.toString();
    }

    private DeliveryRequest getDelivery(UssdSession session) {
        Long deliveryId = session.getTempDeliveryId();
        if (deliveryId == null) return null;
        return deliveryRequestRepository.findById(deliveryId).orElse(null);
    }
}
