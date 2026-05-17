package com.guene.kivuagency.service.reg;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.entity.UserEntity;
import com.guene.kivuagency.repository.UserRepository;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ConfirmStepHandler implements UssdStepHandler {

    private final UserRepository userRepository;

    @Override
    public String getStepName() { return "CONFIRM"; }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {

        if (lastInput.isEmpty()) {
            return "CON Confirm details:\nName: " + session.getFullName() +
                    "\nAddress: " + session.getAddress() +
                    "\n1. Confirm\n2. Cancel";
        }

        if ("1".equals(lastInput)) {
            UserEntity userEntity = new UserEntity();
            userEntity.setPhoneNumber(session.getPhoneNumber());
            userEntity.setFullName(session.getFullName());
            userEntity.setAddress(session.getAddress());
            userRepository.save(userEntity);
            return "END Registration successful! Dial *384*123# to place an order.";
        } else {
            return "END Registration cancelled.";
        }
    }

    @Override
    public String onBack(UssdSession session) {
        session.setAddress(null);
        session.setStep("ASK_ADDRESS");
        return "CON Enter your quarter name:";
    }
}
