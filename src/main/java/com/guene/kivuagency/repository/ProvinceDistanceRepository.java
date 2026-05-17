package com.guene.kivuagency.repository;

import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.entity.ProvinceDistance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProvinceDistanceRepository extends JpaRepository<ProvinceDistance, Long> {

    @Query("SELECT pd FROM ProvinceDistance pd " +
            "JOIN FETCH pd.fromProvince fp " +
            "JOIN FETCH pd.toProvince tp " +
            "ORDER BY fp.name, tp.name")
    List<ProvinceDistance> findAllWithProvinces();

    boolean existsByFromProvinceAndToProvince(Location from, Location to);

    @Query("SELECT pd FROM ProvinceDistance pd WHERE (pd.fromProvince.id = :id1 AND pd.toProvince.id = :id2) " +
            "OR (pd.fromProvince.id = :id2 AND pd.toProvince.id = :id1)")
    Optional<ProvinceDistance> findByAnyDirection(@Param("id1") Long id1, @Param("id2") Long id2);

}
