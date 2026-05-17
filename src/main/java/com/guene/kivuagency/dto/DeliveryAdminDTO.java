package com.guene.kivuagency.dto;


import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.enums.DeliveryRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayDeque;
import java.util.Deque;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAdminDTO {
    private Long id;
    private String customerName;
    private String customerPhone;
    private String pickupPath;
    private String deliveryPath;
    private Double weight;
    private Double cost;
    private DeliveryRequestStatus status;
    private String transporterName;

    public static String buildPath(Location loc) {
        if (loc == null) return "—";
        Deque<String> parts = new ArrayDeque<>();
        Location current = loc;
        while (current != null) {
            parts.addFirst(current.getName());
            current = current.getParent();
        }
        return String.join(" - ", parts);
    }
}