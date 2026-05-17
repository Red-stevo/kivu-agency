package com.guene.kivuagency.repository;

import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.entity.LocationDistance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LocationDistanceRepository extends JpaRepository<LocationDistance, Long> {

    boolean existsByFromLocationAndToLocation(Location from, Location to);

    // For the list view, fetch with locations joined eagerly
    @Query("SELECT d FROM LocationDistance d JOIN FETCH d.fromLocation f JOIN FETCH d.toLocation t " +
            "LEFT JOIN FETCH f.parent pf LEFT JOIN FETCH t.parent pt ORDER BY d.id")
    List<LocationDistance> findAllWithLocations();

    // Optional: for symmetric check (if we store from < to)
    @Query("SELECT d FROM LocationDistance d WHERE (d.fromLocation.id = :id1 AND d.toLocation.id = :id2) " +
            "OR (d.fromLocation.id = :id2 AND d.toLocation.id = :id1)")
    Optional<LocationDistance> findByAnyDirection(@Param("id1") Long id1, @Param("id2") Long id2);

}