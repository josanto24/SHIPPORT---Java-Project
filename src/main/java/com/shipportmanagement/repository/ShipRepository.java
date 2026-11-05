package com.shipportmanagement.repository;

import com.shipportmanagement.model.Ship;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ShipRepository extends JpaRepository<Ship, Long> {
    boolean existsByShipIdIgnoreCase(String shipId);
    boolean existsByShipIdIgnoreCaseAndIdNot(String shipId, Long id);
    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);
    boolean existsByRegistrationNumberIgnoreCaseAndIdNot(String registrationNumber, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Ship s where s.id = :id")
    Optional<Ship> findByIdForUpdate(@Param("id") Long id);
}
