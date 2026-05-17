package com.guene.kivuagency.service.reg;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import org.springframework.stereotype.Component;

@Component
public class AskNameStepHandler implements UssdStepHandler {
    @Override
    public String getStepName() { return "ASK_NAME"; }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        if (lastInput.isEmpty()) {
            return "CON Welcome to Kivu Agency. To register with us.\nEnter your full name:";
        }

        session.setFullName(lastInput);
        session.setStep("ASK_ADDRESS");
        return "CON Enter your quarter name:";
    }

    @Override
    public String onBack(UssdSession session) {
        return "END Goodbye!Thank you for choosing kivu agency";
    }

}
