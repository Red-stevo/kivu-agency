package com.guene.kivuagency.service.delivery;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.entity.UserSavedLocation;
import com.guene.kivuagency.enums.SavedLocationType;
import com.guene.kivuagency.repository.UserSavedLocationRepository;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DlvrSavedLocationsHandler implements UssdStepHandler {

    private final UserSavedLocationRepository savedLocationRepository;
    private static final int PAGE_SIZE = 9;

    @Override
    public String getStepName() {
        return "DLVR_SAVED_LIST";
    }

    @Override
    public String handle(UssdSession session, String fullText, String lastInput) {

        if (session.isShowMenu()) {
            session.setShowMenu(false);
            return showMenu(session);
        }

        if (session.getSavedLocationPage() == null) {
            session.setSavedLocationPage(0);
        }


        if (lastInput.isEmpty()) {
            return showMenu(session);
        }


        int choice;
        try {
            choice = Integer.parseInt(lastInput);
        } catch (NumberFormatException e) {
            return "CON Invalid input. Please enter a number.\n" + showMenu(session);
        }


        if (choice == 9) {
            if (Boolean.TRUE.equals(session.getSavedLocationHasMore())) {
                session.setSavedLocationPage(session.getSavedLocationPage() + 1);
                return showMenu(session);
            } else {

                session.setStep("DLVR_OTHER_PROVINCE");
                clearPaginationState(session);
                session.setShowMenu(true);
                return "";
            }
        }


        List<Long> ids = session.getCurrentPageSavedLocationIds();
        if (choice >= 1 && choice <= (ids != null ? ids.size() : 0)) {
            Long locationId = ids.get(choice - 1);

            String context = session.getLocationContext();
            if ("PICKUP".equals(context)) {
                session.setPickupLocationId(locationId);
                session.setStep("DLVR_DELIVERY_SELECT");
            } else {
                session.setDeliveryLocationId(locationId);
                session.setStep("DLVR_WEIGHT");
            }

            clearPaginationState(session);
            session.setLocationContext(null);
            session.setShowMenu(true);
            return "";
        }

        return "CON Invalid choice. Please try again.\n" + showMenu(session);
    }

    @Override
    public String onBack(UssdSession session) {
        int page = session.getSavedLocationPage() != null ? session.getSavedLocationPage() : 0;
        if (page > 0) {
            session.setSavedLocationPage(page - 1);
            return showMenu(session);
        } else {

            String context = session.getLocationContext();
            clearPaginationState(session);
            session.setLocationContext(null);
            if ("PICKUP".equals(context)) {
                session.setStep("DLVR_PICKUP_SELECT");
            } else {
                session.setStep("DLVR_DELIVERY_SELECT");
            }
            session.setShowMenu(true);
            return "";
        }
    }

    /** Builds the USSD menu for the current page. */
    private String showMenu(UssdSession session) {
        if (session.getSavedLocationPage() == null) {
            session.setSavedLocationPage(0);
        }

        String context = session.getLocationContext();
        SavedLocationType type = SavedLocationType.valueOf(context);
        Long userId = session.getUserId();
        int page = session.getSavedLocationPage();

        List<UserSavedLocation> pageItems = savedLocationRepository
                .findByUserIdAndTypeWithLocationHierarchy(userId, type, PageRequest.of(page, PAGE_SIZE));


        if (pageItems.isEmpty() && page == 0) {
            session.setStep("DLVR_OTHER_PROVINCE");
            clearPaginationState(session);
            session.setShowMenu(true);
            return "";
        }


        boolean hasMore = pageItems.size() == PAGE_SIZE;
        session.setSavedLocationHasMore(hasMore);


        int displayCount = Math.min(8, pageItems.size());
        List<Long> idsToShow = pageItems.subList(0, displayCount).stream()
                .map(usl -> usl.getLocation().getId())
                .collect(Collectors.toList());
        session.setCurrentPageSavedLocationIds(idsToShow);

        StringBuilder menu = new StringBuilder("CON Select saved ");
        menu.append("PICKUP".equals(context) ? "pickup" : "delivery");
        if (page > 0) {
            menu.append(" (page ").append(page + 1).append(")");
        }
        menu.append(":\n");
        for (int i = 0; i < displayCount; i++) {
            menu.append(i + 1).append(". ")
                    .append(buildPath(pageItems.get(i).getLocation()))
                    .append("\n");
        }
        if (hasMore) {
            menu.append("9. More...\n");
        }
        if (page > 0) {
            menu.append("0. Previous page\n");
        } else {
            menu.append("0. Back\n");
        }
        return menu.toString();
    }

    private void clearPaginationState(UssdSession session) {
        session.setSavedLocationPage(null);
        session.setCurrentPageSavedLocationIds(null);
        session.setSavedLocationHasMore(null);
    }

    private String buildPath(Location quarter) {
        StringBuilder path = new StringBuilder();
        if (quarter.getParent() != null) {
            Location commune = quarter.getParent();
            if (commune.getParent() != null) {
                path.append(commune.getParent().getName()).append(" > ");
            }
            path.append(commune.getName()).append(" > ");
        }
        path.append(quarter.getName());
        return path.toString();
    }
}