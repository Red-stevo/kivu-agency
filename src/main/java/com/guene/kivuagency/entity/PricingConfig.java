package com.guene.kivuagency.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PricingConfig {
    @Id
    private String configKey;
    private BigDecimal configValue;

    public String getDisplayLabel() {
        return switch (configKey) {
            case "BASE_FARE"    -> "BASE FARE(KSH)";
            case "PRICE_PER_KG" -> "PRICE PER KG(KSH/kg)";
            case "PRICE_PER_KM" -> "PRICE PER KM(KSH/km)";
            default             -> configKey;
        };
    }
}

