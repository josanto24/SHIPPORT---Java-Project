package com.shipportmanagement.repository;

import com.shipportmanagement.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    boolean existsByShip_Id(Long shipId);
    boolean existsByPort_Id(Long portId);
    boolean existsByBerth_Id(Long berthId);

    List<Schedule> findByShip_Id(Long shipId);

    List<Schedule> findByOwnerUser_UsernameIgnoreCase(String username);

    @Query("select distinct s.ship.id from Schedule s where s.port.id = :portId " +
            "and s.ship is not null and s.arrivalTime is not null and s.departureTime is not null " +
            "and s.arrivalTime < s.departureTime and s.departureTime > :asOf " +
            "and (s.status is null or lower(s.status) <> 'cancelled')")
    List<Long> findScheduledShipIdsForPort(@Param("portId") Long portId,
                                           @Param("asOf") LocalDateTime asOf);

    @Query("select s from Schedule s where s.berth.id = :berthId " +
            "and s.arrivalTime < :departure and s.departureTime > :arrival " +
            "and (s.status is null or trim(s.status) = '' " +
            "or lower(trim(s.status)) in ('scheduled', 'arrived', 'delayed', 'confirmed')) " +
            "and (:excludeId is null or s.id <> :excludeId)")
    List<Schedule> findOverlappingAllocations(@Param("berthId") Long berthId,
                                              @Param("arrival") LocalDateTime arrival,
                                              @Param("departure") LocalDateTime departure,
                                              @Param("excludeId") Long excludeId);
}
