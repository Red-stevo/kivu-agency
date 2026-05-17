package com.guene.kivuagency.service.transporter;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.entity.DeliveryRequest;
import com.guene.kivuagency.enums.DeliveryRequestStatus;
import com.guene.kivuagency.repository.DeliveryRequestRepository;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TransporterMainMenuHandler implements UssdStepHandler {

    private final DeliveryRequestRepository deliveryRequestRepository;

    @Override
    public String getStepName() {
        return "TRANSPORTER_MAIN_MENU";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return buildMainMenu(session);
        }


        List<DeliveryRequest> deliveries = getActiveDeliveries(session.getTransporterId());
        if (lastInput.isEmpty()) {
            return buildMainMenu(session);
        }

        if ("0".equals(lastInput)) {
            return "END Goodbye!";
        }

        int choice;
        try {
            choice = Integer.parseInt(lastInput);
        } catch (NumberFormatException e) {
            return "CON Invalid choice.\n" + buildMainMenu(session);
        }

        if (choice >= 1 && choice <= deliveries.size()) {
            DeliveryRequest delivery = deliveries.get(choice - 1);
            session.setTempDeliveryId(delivery.getId());
            session.setShowMenu(true);
            session.setStep("TRANSPORTER_UPDATE_STATUS");
            return "";
        }

        return "CON Invalid choice.\n" + buildMainMenu(session);
    }

    @Override
    public String onBack(UssdSession session) {
        session.setShowMenu(true);
        return "";
    }

    private String buildMainMenu(UssdSession session) {
        List<DeliveryRequest> deliveries = getActiveDeliveries(session.getTransporterId());
        if (deliveries.isEmpty()) {
            return "END You have no active deliveries.";
        }

        StringBuilder sb = new StringBuilder("CON Your Deliveries:\n");
        for (int i = 0; i < deliveries.size(); i++) {
            DeliveryRequest d = deliveries.get(i);
            sb.append(i + 1).append(". ")
                    .append(d.getTrackingCode())
                    .append(" (").append(d.getStatus().getDisplayName()).append(")\n");
        }
        sb.append("0. Exit");
        return sb.toString();
    }

    private List<DeliveryRequest> getActiveDeliveries(Long transporterId) {
        return deliveryRequestRepository.findByTransporterIdAndStatusNotIn(transporterId,
                List.of(DeliveryRequestStatus.DELIVERED, DeliveryRequestStatus.CANCELLED)
        );
    }
}