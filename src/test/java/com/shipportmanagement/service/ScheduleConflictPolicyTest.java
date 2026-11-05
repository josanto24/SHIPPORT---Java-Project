package com.shipportmanagement.service;

import com.shipportmanagement.model.Berth;
import com.shipportmanagement.model.Port;
import com.shipportmanagement.model.Schedule;
import com.shipportmanagement.model.Ship;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleConflictPolicyTest {
    private static final LocalDateTime ARRIVAL = LocalDateTime.of(2027, 4, 10, 10, 0);
    private static final LocalDateTime DEPARTURE = LocalDateTime.of(2027, 4, 10, 12, 0);

    @Test
    void sameShipOverlappingOnDifferentBerthsConflicts() {
        Schedule existing = booking(7L, 21L, 31L, "Scheduled", ARRIVAL, DEPARTURE);
        Schedule attempted = booking(7L, 21L, 32L, "Scheduled", ARRIVAL.plusMinutes(30), DEPARTURE.plusMinutes(30));

        assertTrue(ScheduleConflictPolicy.hasOverlap(List.of(existing), 7L,
                attempted.getArrivalTime(), attempted.getDepartureTime(), null));
    }

    @Test
    void sameShipOverlappingAcrossPortsConflicts() {
        Schedule existing = booking(7L, 21L, 31L, "CONFIRMED", ARRIVAL, DEPARTURE);
        Schedule attempted = booking(7L, 22L, 42L, "PENDING", ARRIVAL.minusMinutes(30), DEPARTURE.minusMinutes(30));

        assertTrue(ScheduleConflictPolicy.hasOverlap(List.of(existing), 7L,
                attempted.getArrivalTime(), attempted.getDepartureTime(), null));
    }

    @Test
    void sameShipNonOverlappingBookingsAreAllowed() {
        Schedule existing = booking(7L, 21L, 31L, "Arrived", ARRIVAL, DEPARTURE);

        assertFalse(ScheduleConflictPolicy.hasOverlap(List.of(existing), 7L,
                DEPARTURE.plusMinutes(1), DEPARTURE.plusHours(2), null));
    }

    @Test
    void adjacentBookingsAreAllowed() {
        Schedule existing = booking(7L, 21L, 31L, "Delayed", ARRIVAL, DEPARTURE);

        assertFalse(ScheduleConflictPolicy.hasOverlap(List.of(existing), 7L,
                DEPARTURE, DEPARTURE.plusHours(1), null));
    }

    @Test
    void pendingRejectedCancelledAndOtherInactiveSchedulesDoNotBlock() {
        for (String status : List.of("PENDING", "REJECTED", "Cancelled", "Completed")) {
            Schedule existing = booking(7L, 21L, 31L, status, ARRIVAL, DEPARTURE);
            assertFalse(ScheduleConflictPolicy.hasOverlap(List.of(existing), 7L,
                    ARRIVAL, DEPARTURE, null), status + " must not block another booking");
        }
    }

    @Test
    void approvalExcludesTheRequestBeingApproved() {
        Schedule request = booking(7L, 21L, 31L, "PENDING", ARRIVAL, DEPARTURE);
        request.setId(99L);
        request.setStatus("CONFIRMED");

        assertFalse(ScheduleConflictPolicy.hasOverlap(List.of(request), 7L,
                ARRIVAL, DEPARTURE, 99L));
    }

    private Schedule booking(Long shipId, Long portId, Long berthId, String status,
                             LocalDateTime arrival, LocalDateTime departure) {
        Ship ship = new Ship();
        ship.setId(shipId);
        Port port = new Port();
        port.setId(portId);
        Berth berth = new Berth();
        berth.setId(berthId);
        berth.setPort(port);
        Schedule schedule = new Schedule();
        schedule.setShip(ship);
        schedule.setPort(port);
        schedule.setBerth(berth);
        schedule.setStatus(status);
        schedule.setArrivalTime(arrival);
        schedule.setDepartureTime(departure);
        return schedule;
    }
}
