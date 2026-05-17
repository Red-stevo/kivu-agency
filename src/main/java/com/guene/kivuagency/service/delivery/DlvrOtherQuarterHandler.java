package com.guene.kivuagency.service.delivery;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.enums.LocationType;
import com.guene.kivuagency.repository.LocationRepository;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DlvrOtherQuarterHandler implements UssdStepHandler {

    private final LocationRepository locationRepository;

    @Override
    public String getStepName() {
        return "DLVR_OTHER_QUARTER";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        Long communeId = session.getCommuneId();
        if (communeId == null) {
            session.setShowMenu(true);
            session.setStep("DLVR_OTHER_COMMUNE");
            return "";
        }


        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return getQuarterMenu(communeId);
        }

        String context = session.getLocationContext();

        int choice;
        try {
            choice = Integer.parseInt(lastInput);
        } catch (NumberFormatException e) {
            return "CON Invalid input.\n" + getQuarterMenu(communeId);
        }

        if (choice == 0) {
            session.setCommuneId(null);
            session.setShowMenu(true);
            session.setStep("DLVR_OTHER_COMMUNE");
            return "";
        }

        List<Location> quarters = locationRepository.findByTypeAndParentId(LocationType.QUARTER, communeId);
        if (choice >= 1 && choice <= quarters.size()) {
            Location quarter = quarters.get(choice - 1);

            if ("PICKUP".equals(context)) {
                session.setPickupLocationId(quarter.getId());
                session.setStep("DLVR_DELIVERY_SELECT");
            } else {
                session.setDeliveryLocationId(quarter.getId());
                session.setStep("DLVR_WEIGHT");
            }


            session.setProvinceId(null);
            session.setCommuneId(null);
            session.setLocationContext(null);
            session.setShowMenu(true);

            return "";
        }

        return "CON Invalid choice.\n" + getQuarterMenu(communeId);
    }

    @Override
    public String onBack(UssdSession session) {
        session.setCommuneId(null);
        session.setShowMenu(true);
        session.setStep("DLVR_OTHER_COMMUNE");
        return "";
    }

    private String getQuarterMenu(Long communeId) {
        List<Location> quarters = locationRepository.findByTypeAndParentId(LocationType.QUARTER, communeId);
        StringBuilder menu = new StringBuilder("CON Select Quarter:\n");
        for (int i = 0; i < quarters.size(); i++) {
            menu.append(i + 1).append(". ").append(quarters.get(i).getName()).append("\n");
        }
        menu.append("0. Back");
        return menu.toString();
    }
}