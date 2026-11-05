package com.shipportmanagement.service;

import com.shipportmanagement.model.Schedule;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Shared ship-level interval and active-status rule for schedule validation. */
final class ScheduleConflictPolicy {
    private static final Set<String> ACTIVE_STATUSES = Set.of("scheduled", "arrived", "delayed", "confirmed");

    private ScheduleConflictPolicy() { }

    static boolean hasOverlap(List<Schedule> schedules, Long shipId, LocalDateTime arrival,
                              LocalDateTime departure, Long excludeId) {
        return schedules.stream().anyMatch(existing -> existing.getShip() != null
                && shipId.equals(existing.getShip().getId())
                && (excludeId == null || !excludeId.equals(existing.getId()))
                && isActive(existing.getStatus())
                && existing.getArrivalTime() != null && existing.getDepartureTime() != null
                && existing.getArrivalTime().isBefore(departure)
                && existing.getDepartureTime().isAfter(arrival));
    }

    private static boolean isActive(String status) {
        if (status == null || status.isBlank()) return true;
        return ACTIVE_STATUSES.contains(status.trim().toLowerCase(Locale.ROOT));
    }
}
