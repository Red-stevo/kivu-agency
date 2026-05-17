package com.guene.kivuagency.service.delivery;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import org.springframework.stereotype.Component;

@Component
public class DlvrPickupSelectHandler implements UssdStepHandler {

    @Override
    public String getStepName() {
        return "DLVR_PICKUP_SELECT";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        if (lastInput.isEmpty()) {
            return "CON Pickup Location:\n1. My Address\n2. Saved Locations\n3. Other Location";
        }

        return switch (lastInput) {
            case "1" -> {
                session.setStep("DLVR_PICKUP_MY_ADDRESS");
                yield "";
            }
            case "2" -> {
                session.setLocationContext("PICKUP");
                session.setStep("DLVR_SAVED_LIST");
                yield "";
            }
            case "3" -> {
                session.setLocationContext("PICKUP");
                session.setShowMenu(true);
                session.setStep("DLVR_OTHER_PROVINCE");
                yield "";
            }

            default -> "CON Invalid choice\nPickup Location:\n1. My Address\n2. Saved Locations\n3. Other Location";
        };
    }

    @Override
    public String onBack(UssdSession session) {
        session.setStep("MAIN_MENU");
        return "CON Main Menu:\n1. Make Delivery Request\n2. Track Request\n3. Give Review";
    }
}
