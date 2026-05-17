package com.guene.kivuagency.service;

import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.entity.ProvinceDistance;
import com.guene.kivuagency.enums.LocationType;
import com.guene.kivuagency.repository.LocationRepository;
import com.guene.kivuagency.repository.ProvinceDistanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProvinceDistanceService {
    private final ProvinceDistanceRepository provinceDistanceRepository;
    private final LocationRepository locationRepository;

    public ProvinceDistance addProvinceDistance(Long fromProvinceId, Long toProvinceId, double km) {
        if (fromProvinceId.equals(toProvinceId)) {
            throw new IllegalArgumentException("Cannot set distance to the same province.");
        }
        Location from = locationRepository.findById(fromProvinceId)
                .orElseThrow(() -> new IllegalArgumentException("From province not found"));
        Location to = locationRepository.findById(toProvinceId)
                .orElseThrow(() -> new IllegalArgumentException("To province not found"));
        if (from.getType() != LocationType.PROVINCE || to.getType() != LocationType.PROVINCE) {
            throw new IllegalArgumentException("Only provinces can have province distances.");
        }

        // Always store smaller ID first
        if (fromProvinceId > toProvinceId) {
            var temp = from; from = to; to = temp;
        }
        if (provinceDistanceRepository.existsByFromProvinceAndToProvince(from, to)) {
            throw new IllegalArgumentException("Distance already exists for this pair.");
        }

        ProvinceDistance pd = new ProvinceDistance();
        pd.setFromProvince(from);
        pd.setToProvince(to);
        pd.setDistanceKm(km);
        return provinceDistanceRepository.save(pd);
    }

    public List<ProvinceDistance> getAllProvinceDistances() {
        return provinceDistanceRepository.findAllWithProvinces();
    }
}