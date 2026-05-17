package com.guene.kivuagency.enums;

import lombok.Getter;

@Getter
public enum DeliveryRequestStatus {
    PENDING_PAYMENT("Pending Payment"),
    PAID("Paid"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String displayName;

    DeliveryRequestStatus(String displayName) {
        this.displayName = displayName;
    }

}
