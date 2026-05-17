package com.guene.kivuagency.service.delivery;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import org.springframework.stereotype.Component;

@Component
public class DlvrDescriptionHandler implements UssdStepHandler {

    @Override
    public String getStepName() {
        return "DLVR_DESCRIPTION";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return "CON Enter a short description of the goods:\n0. Back";
        }


        if (lastInput.isEmpty()) {
            return "CON Enter a short description of the goods:\n0. Back";
        }


        if ("0".equals(lastInput)) {
            session.setDescription(null);
            session.setShowMenu(true);
            session.setStep("DLVR_WEIGHT");
            return "";
        }


        String description = lastInput.trim();
        if (description.isEmpty()) {
            return "CON Description cannot be empty. Please enter a short description:\n0. Back";
        }

        if (description.length() > 100) {
            description = description.substring(0, 100);
        }

        session.setDescription(description);
        session.setShowMenu(true);
        session.setStep("DLVR_CONFIRM");
        return "";
    }

    @Override
    public String onBack(UssdSession session) {
        session.setDescription(null);
        session.setShowMenu(true);
        session.setStep("DLVR_WEIGHT");
        return "";
    }
}