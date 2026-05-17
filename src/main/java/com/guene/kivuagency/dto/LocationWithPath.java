package com.guene.kivuagency.dto;

import com.guene.kivuagency.enums.LocationType;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data @AllArgsConstructor
public class LocationWithPath {
    private Long id;
    private String name;
    private LocationType type;
    private String fullPath;
    private Long parentId;
    private Double distanceFromParent;
}