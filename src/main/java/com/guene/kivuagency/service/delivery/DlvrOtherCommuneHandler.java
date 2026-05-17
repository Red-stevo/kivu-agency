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
public class DlvrOtherCommuneHandler implements UssdStepHandler {

    private final LocationRepository locationRepository;

    @Override
    public String getStepName() {
        return "DLVR_OTHER_COMMUNE";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {
        Long provinceId = session.getProvinceId();
        if (provinceId == null) {
            session.setShowMenu(true);
            session.setStep("DLVR_OTHER_PROVINCE");
            return "";
        }


        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return getCommuneMenu(provinceId);
        }


        int choice;
        try {
            choice = Integer.parseInt(lastInput);
        } catch (NumberFormatException e) {
            return "CON Invalid input.\n" + getCommuneMenu(provinceId);
        }

        if (choice == 0) {

            session.setProvinceId(null);
            session.setShowMenu(true);
            session.setStep("DLVR_OTHER_PROVINCE");
            return "";
        }

        List<Location> communes = locationRepository.findByTypeAndParentId(LocationType.COMMUNE, provinceId);
        if (choice >= 1 && choice <= communes.size()) {
            Location commune = communes.get(choice - 1);
            session.setCommuneId(commune.getId());
            session.setShowMenu(true);
            session.setStep("DLVR_OTHER_QUARTER");
            return "";
        }

        return "CON Invalid choice.\n" + getCommuneMenu(provinceId);
    }

    @Override
    public String onBack(UssdSession session) {
        session.setProvinceId(null);
        session.setShowMenu(true);
        session.setStep("DLVR_OTHER_PROVINCE");
        return "";
    }

    private String getCommuneMenu(Long provinceId) {
        List<Location> communes = locationRepository.findByTypeAndParentId(LocationType.COMMUNE, provinceId);
        StringBuilder menu = new StringBuilder("CON Select Commune:\n");
        for (int i = 0; i < communes.size(); i++) {
            menu.append(i + 1).append(". ").append(communes.get(i).getName()).append("\n");
        }
        menu.append("0. Back");
        return menu.toString();
    }
}