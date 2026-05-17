package com.guene.kivuagency.service.delivery;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import org.springframework.stereotype.Component;

@Component
public class DlvrWeightHandler implements UssdStepHandler {

    @Override
    public String getStepName() {
        return "DLVR_WEIGHT";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return "CON Enter estimated weight of goods (kg):\n0. Back";
        }

        if (lastInput.isEmpty()) {
            return "CON Enter estimated weight of goods (kg):\n0. Back";
        }

        if ("0".equals(lastInput)) {
            session.setEstimatedWeight(null);
            session.setShowMenu(true);
            session.setStep("DLVR_DELIVERY_SELECT");
            return "";
        }

        double weight;
        try {
            weight = Double.parseDouble(lastInput);
        } catch (NumberFormatException e) {
            return "CON Invalid weight. Please enter a number (e.g., 2.5):\n0. Back";
        }

        if (weight <= 0) {
            return "CON Weight must be greater than 0. Please enter a valid weight (kg):\n0. Back";
        }


        session.setEstimatedWeight(weight);
        session.setShowMenu(true);
        session.setStep("DLVR_DESCRIPTION");
        return "";
    }

    @Override
    public String onBack(UssdSession session) {
        session.setEstimatedWeight(null);
        session.setShowMenu(true);
        session.setStep("DLVR_DELIVERY_SELECT");
        return "";
    }
}