package com.guene.kivuagency.service.ServiceI;

import com.guene.kivuagency.dto.UssdSession;

public interface UssdStepHandler {
    String getStepName();
    String handle(UssdSession session, String fullText, String lastInput);
    String onBack(UssdSession session);
}