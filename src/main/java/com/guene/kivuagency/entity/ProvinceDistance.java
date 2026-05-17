package com.guene.kivuagency.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProvinceDistance {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_province_id", nullable = false)
    private Location fromProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_province_id", nullable = false)
    private Location toProvince;

    private double distanceKm;
}