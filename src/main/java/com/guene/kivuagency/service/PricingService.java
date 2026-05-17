package com.guene.kivuagency.service;

import com.guene.kivuagency.entity.PricingConfig;
import com.guene.kivuagency.repository.PricingConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PricingService {
    private final PricingConfigRepository repo;

    public List<PricingConfig> getAll() {
        return repo.findAll();
    }

    public void updateAll(List<PricingConfig> configs) {
        repo.saveAll(configs);
    }
}