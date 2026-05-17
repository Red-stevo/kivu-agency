package com.guene.kivuagency.service;

import com.guene.kivuagency.dto.LocationWithPath;
import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.enums.LocationType;
import com.guene.kivuagency.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationRepository locationRepository;

    public Location createLocation(String name, String type, Long parentId) {
        LocationType locationType = LocationType.valueOf(type.toUpperCase());
        Location parent = null;
        if (parentId != null) {
            parent = locationRepository.findById(parentId)
                    .orElseThrow(() -> new IllegalArgumentException("Parent location not found"));
        }
        Location location = new Location();
        location.setName(name);
        location.setType(locationType);
        location.setParent(parent);
        return locationRepository.save(location);
    }

    public List<Location> getLocationsByType(String type) {
        LocationType locationType = LocationType.valueOf(type.toUpperCase());
        return locationRepository.findByType(locationType);
    }


    private String buildFullPath(Location loc) {
        Deque<String> parts = new ArrayDeque<>();
        Location current = loc;
        while (current != null) {
            parts.addFirst(current.getName());
            current = current.getParent();
        }
        return String.join(" > ", parts);
    }

    public List<LocationWithPath> getAllLocationsWithPaths() {
        return locationRepository.findAllWithParent().stream()
                .map(this::toLocationWithPath)
                .collect(Collectors.toList());
    }

    private LocationWithPath toLocationWithPath(Location loc) {
        String path = buildFullPath(loc);
        return new LocationWithPath(
                loc.getId(),
                loc.getName(),
                loc.getType(),
                path,
                loc.getParent() != null ? loc.getParent().getId() : null,
                loc.getDistanceFromParent()
        );
    }


    public void updateDistanceFromParent(Long locationId, Double distance) {
        Location loc = locationRepository.findById(locationId)
                .orElseThrow(() -> new IllegalArgumentException("Location not found"));
        if (loc.getType() == LocationType.PROVINCE) {
            throw new IllegalArgumentException("Provinces do not have a parent distance");
        }
        loc.setDistanceFromParent(distance);
        locationRepository.save(loc);
    }


}