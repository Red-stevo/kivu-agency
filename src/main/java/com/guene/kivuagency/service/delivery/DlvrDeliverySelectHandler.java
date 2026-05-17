package com.guene.kivuagency.service.delivery;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import org.springframework.stereotype.Component;

@Component
public class DlvrDeliverySelectHandler implements UssdStepHandler {

    @Override
    public String getStepName() {
        return "DLVR_DELIVERY_SELECT";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {

        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return "CON Delivery Location:\n1. My Address\n2. Saved Locations\n3. Other Location";
        }

        if (lastInput.isEmpty()) {
            return "CON Delivery Location:\n1. My Address\n2. Saved Locations\n3. Other Location";
        }

        return switch (lastInput) {
            case "1" -> {
                session.setStep("DLVR_DELIVERY_MY_ADDRESS");
                yield "";
            }
            case "2" -> {
                session.setLocationContext("DELIVERY");
                session.setShowMenu(true);
                session.setStep("DLVR_SAVED_LIST");
                yield "";
            }
            case "3" -> {
                session.setLocationContext("DELIVERY");
                session.setShowMenu(true);
                session.setStep("DLVR_OTHER_PROVINCE");
                yield "";
            }
            default -> "CON Invalid choice\nDelivery Location:\n1. My Address\n2. Saved Locations\n3. Other Location";
        };
    }

    @Override
    public String onBack(UssdSession session) {
        session.setShowMenu(true);
        session.setStep("DLVR_PICKUP_SELECT");
        return "";
    }
}