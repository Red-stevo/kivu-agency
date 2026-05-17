package com.guene.kivuagency.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DistanceWithPaths {
    private Long id;
    private String fromPath;
    private String toPath;
    private double distanceKm;
}
