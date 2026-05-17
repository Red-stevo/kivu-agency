package com.guene.kivuagency.service;

import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.entity.ProvinceDistance;
import com.guene.kivuagency.enums.LocationType;
import com.guene.kivuagency.repository.LocationRepository;
import com.guene.kivuagency.repository.PricingConfigRepository;
import com.guene.kivuagency.repository.ProvinceDistanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeliveryCostService {

    private final LocationRepository locationRepository;
    private final ProvinceDistanceRepository provinceDistanceRepository;
    private final PricingConfigRepository pricingConfigRepository;

    /**
     * Compute the total cost = base fare + (weight * pricePerKg) + (distance * pricePerKm).
     */
    public double calculateCost(Long pickupQuarterId, Long deliveryQuarterId, double weightKg) {
        double distance = calculateDistanceBetweenQuarters(pickupQuarterId, deliveryQuarterId);
        double baseFare = getConfig("BASE_FARE", 2.0);
        double pricePerKg = getConfig("PRICE_PER_KG", 0.5);
        double pricePerKm = getConfig("PRICE_PER_KM", 1.0);

        return baseFare + (weightKg * pricePerKg) + (distance * pricePerKm);
    }

    private double calculateDistanceBetweenQuarters(Long quarter1Id, Long quarter2Id) {
        Location q1 = locationRepository.findById(quarter1Id).orElseThrow();
        Location q2 = locationRepository.findById(quarter2Id).orElseThrow();

        Location province1 = getProvince(q1);
        Location province2 = getProvince(q2);

        double dist;
        if (province1.getId().equals(province2.getId())) {
            dist = Math.abs(pathDistanceToProvince(q1) - pathDistanceToProvince(q2));
        } else {
            double d1 = pathDistanceToProvince(q1);
            double d2 = pathDistanceToProvince(q2);
            double provinceDist = getProvinceDistance(province1.getId(), province2.getId());
            dist = d1 + d2 + provinceDist;
        }
        return dist;
    }

    private double pathDistanceToProvince(Location loc) {
        double total = 0;
        Location current = loc;
        while (current != null && current.getType() != LocationType.PROVINCE) {
            if (current.getDistanceFromParent() != null) {
                total += current.getDistanceFromParent();
            }
            current = current.getParent();
        }
        return total;
    }

    private Location getProvince(Location loc) {
        while (loc != null && loc.getType() != LocationType.PROVINCE) {
            loc = loc.getParent();
        }
        return loc;
    }

    private double getProvinceDistance(Long p1Id, Long p2Id) {
        if (p1Id > p2Id) { var tmp = p1Id; p1Id = p2Id; p2Id = tmp; }


        ProvinceDistance pd = provinceDistanceRepository.findByAnyDirection(p1Id, p2Id)
                .orElseThrow(() -> new IllegalStateException("Province distance not defined for provinces "));
        return pd.getDistanceKm();
    }

    private double getConfig(String key, double defaultValue) {
        return pricingConfigRepository.findById(key)
                .map(pc -> pc.getConfigValue().doubleValue())
                .orElse(defaultValue);
    }
}
