package com.guene.kivuagency.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UssdSession {
    private String sessionId;
    private String phoneNumber;
    private String step;
    private String fullName;
    private String address;
    private Long pickupLocationId;
    private Long deliveryLocationId;
    private Double estimatedWeight;
    private String description;
    private Long userId;
    private String locationContext;
    private Integer savedLocationPage;
    private List<Long> currentPageSavedLocationIds;
    private Boolean savedLocationHasMore;
    private Long provinceId;
    private Long communeId;
    private boolean showMenu;
    private Double calculatedCost;
    private String reviewStep;
    private Long tempDeliveryId;
    private int reviewRating;
    private String reviewComment;
    private Long transporterId;
}
