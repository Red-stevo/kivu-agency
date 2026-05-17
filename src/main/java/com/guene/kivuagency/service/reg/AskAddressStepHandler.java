package com.guene.kivuagency.service.reg;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import org.springframework.stereotype.Component;

@Component
public class AskAddressStepHandler implements UssdStepHandler {
    @Override
    public String getStepName() { return "ASK_ADDRESS"; }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        if (lastInput.isEmpty()) {
            return "CON Enter your quarter name:";
        }

        session.setAddress(lastInput);
        session.setStep("CONFIRM");
        return "CON Confirm details:\nName: " + session.getFullName() +
                "\nAddress: " + session.getAddress() +
                "\n1. Confirm\n2. Cancel";
    }

    @Override
    public String onBack(UssdSession session) {
        session.setFullName(null);
        session.setStep("ASK_NAME");
        return "CON Enter your full name:";
    }
}