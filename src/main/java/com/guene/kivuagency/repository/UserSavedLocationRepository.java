package com.guene.kivuagency.repository;

import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.entity.UserEntity;
import com.guene.kivuagency.entity.UserSavedLocation;
import com.guene.kivuagency.enums.SavedLocationType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserSavedLocationRepository extends JpaRepository<UserSavedLocation, Long> {

    @Query("SELECT usl FROM UserSavedLocation usl " +
            "JOIN FETCH usl.location l " +
            "JOIN FETCH l.parent c " +
            "JOIN FETCH c.parent p " +
            "WHERE usl.userEntity.id = :userId AND usl.type = :type " +
            "ORDER BY usl.lastUsed DESC")
    List<UserSavedLocation> findByUserIdAndTypeWithLocationHierarchy(
            @Param("userId") Long userId,
            @Param("type") SavedLocationType type,
            Pageable pageable);


    Optional<UserSavedLocation> findByUserEntityAndLocationAndType(UserEntity user, Location location, SavedLocationType type);
}
