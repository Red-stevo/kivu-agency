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
public class DlvrOtherProvinceHandler implements UssdStepHandler {

    private final LocationRepository locationRepository;

    @Override
    public String getStepName() {
        return "DLVR_OTHER_PROVINCE";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        String context = session.getLocationContext();

        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return getProvinceMenu();
        }


        int choice;
        try {
            choice = Integer.parseInt(lastInput);
        } catch (NumberFormatException e) {
            return "CON Invalid input. Enter a number.\n" + getProvinceMenu();
        }

        if (choice == 0) {
            return goBackToLocationSelect(session, context);
        }

        List<Location> provinces = locationRepository.findByTypeAndParentIsNull(LocationType.PROVINCE);
        if (choice >= 1 && choice <= provinces.size()) {
            Location province = provinces.get(choice - 1);
            session.setProvinceId(province.getId());
            session.setShowMenu(true);
            session.setStep("DLVR_OTHER_COMMUNE");
            return "";
        }

        return "CON Invalid choice.\n" + getProvinceMenu();
    }

    @Override
    public String onBack(UssdSession session) {
        String context = session.getLocationContext();
        if (context == null) {
            return "END An error occurred.";
        }
        if ("PICKUP".equals(context)) {
            session.setStep("DLVR_PICKUP_SELECT");
        } else {
            session.setStep("DLVR_DELIVERY_SELECT");
        }
        session.setProvinceId(null);
        return "";
    }

    private String goBackToLocationSelect(UssdSession session, String context) {
        if ("PICKUP".equals(context)) {
            session.setStep("DLVR_PICKUP_SELECT");
        } else {
            session.setStep("DLVR_DELIVERY_SELECT");
        }
        session.setProvinceId(null);
        return "";
    }

    private String getProvinceMenu() {
        List<Location> provinces = locationRepository.findByTypeAndParentIsNull(LocationType.PROVINCE);
        StringBuilder menu = new StringBuilder("CON Select Province:\n");
        for (int i = 0; i < provinces.size(); i++) {
            menu.append(i + 1).append(". ").append(provinces.get(i).getName()).append("\n");
        }
        menu.append("0. Back");
        return menu.toString();
    }
}