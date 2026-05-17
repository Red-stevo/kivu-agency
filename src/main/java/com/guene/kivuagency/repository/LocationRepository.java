package com.guene.kivuagency.repository;

import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.enums.LocationType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {

    Optional<Location> findByNameIgnoreCaseAndType(String name, LocationType type);

    List<Location> findByTypeAndParentIsNull(LocationType type);

    List<Location> findByTypeAndParentId(LocationType type, Long parentId);

    List<Location> findByType(LocationType type);

    @Query("SELECT l FROM Location l LEFT JOIN FETCH l.parent")
    List<Location> findAllWithParent();

    List<Location> findTop10ByTypeAndNameContainingIgnoreCase(LocationType type, String name, Pageable pageable);

}
