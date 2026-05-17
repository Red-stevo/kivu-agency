package com.guene.kivuagency.service.delivery;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.entity.UserEntity;
import com.guene.kivuagency.enums.LocationType;
import com.guene.kivuagency.repository.LocationRepository;
import com.guene.kivuagency.repository.UserRepository;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DlvrDeliveryMyAddressHandler implements UssdStepHandler {

    private final UserRepository userRepository;
    private final LocationRepository locationRepository;

    @Override
    public String getStepName() {
        return "DLVR_DELIVERY_MY_ADDRESS";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        UserEntity userEntity = userRepository.findByPhoneNumberWithQuarter(session.getPhoneNumber())
                .orElse(null);

        Long quarterId = null;

        if (userEntity != null && userEntity.getQuarter() != null) {
            quarterId = userEntity.getQuarter().getId();
        }


        if (quarterId == null && userEntity != null && userEntity.getAddress() != null) {
            Optional<Location> optQuarter = locationRepository
                    .findByNameIgnoreCaseAndType(userEntity.getAddress(), LocationType.QUARTER);
            if (optQuarter.isPresent()) {
                quarterId = optQuarter.get().getId();
                userEntity.setQuarter(optQuarter.get());
                userRepository.save(userEntity);
            }
        }

        if (quarterId == null) {
            session.setLocationContext("DELIVERY");
            session.setShowMenu(true);
            session.setStep("DLVR_DELIVERY_OTHER_PROVINCE");
            return "";
        }


        session.setDeliveryLocationId(quarterId);
        session.setShowMenu(true);
        session.setStep("DLVR_WEIGHT");
        return "";
    }

    @Override
    public String onBack(UssdSession session) {
        session.setDeliveryLocationId(null);
        session.setShowMenu(true);
        session.setStep("DLVR_DELIVERY_SELECT");
        return "";
    }
}