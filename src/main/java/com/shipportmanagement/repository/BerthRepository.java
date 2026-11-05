package com.shipportmanagement.repository;

import com.shipportmanagement.model.Berth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;

public interface BerthRepository extends JpaRepository<Berth, Long> {
    boolean existsByBerthIdIgnoreCase(String berthId);
    boolean existsByBerthIdIgnoreCaseAndIdNot(String berthId, Long id);
    boolean existsByPort_Id(Long portId);
    List<Berth> findByPort_Id(Long portId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Berth b where b.id = :id")
    Optional<Berth> findByIdForUpdate(@Param("id") Long id);
}
