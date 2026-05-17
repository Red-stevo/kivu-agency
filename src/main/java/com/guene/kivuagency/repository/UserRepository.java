package com.guene.kivuagency.repository;

import com.guene.kivuagency.entity.UserEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Transactional
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByPhoneNumber(String phoneNumber);
    boolean existsByPhoneNumber(String phoneNumber);

    @Query("select u.id from UserEntity u where  u.phoneNumber = :phoneNumber")
    Optional<Long> findUserIdByPhoneNumber(String phoneNumber);

    @Query("SELECT u FROM UserEntity u LEFT JOIN FETCH u.quarter WHERE u.phoneNumber = :phoneNumber")
    Optional<UserEntity> findByPhoneNumberWithQuarter(@Param("phoneNumber") String phoneNumber);

}
