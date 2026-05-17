package com.guene.kivuagency.service;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import org.springframework.stereotype.Component;

@Component
public class MainMenuHandler implements UssdStepHandler {
    @Override
    public String getStepName() { return "MAIN_MENU"; }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        if (lastInput.isEmpty()) {
            return "CON Main Menu:\n1. Make Delivery Request\n2. Track Request\n3. Give Review";
        }

        return switch (lastInput) {
            case "1" -> {
                session.setStep("DLVR_PICKUP_SELECT");
                yield "CON Pickup Location:\n1. My Address\n2. Saved Locations\n3. Other Location";
            }
            case "2" -> {
                session.setShowMenu(true);
                session.setStep("TRACK_REQUEST");
                yield "";
            }
            case "3" -> {
                session.setShowMenu(true);
                session.setStep("DLVR_REVIEW");
                yield "";
            }
            default -> "CON Invalid choice\n" + getMenuText();
        };
    }

    @Override
    public String onBack(UssdSession session) {
        return "END Thank you for using Kivu Agency. Goodbye!";
    }

    private String getMenuText() {
        return "Main Menu:\n1. Make Delivery Request\n2. Track Request\n3. Give Review";
    }
}
