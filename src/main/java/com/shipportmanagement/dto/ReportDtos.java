package com.shipportmanagement.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Read-only report contracts; operational JPA entities are never serialized directly. */
public final class ReportDtos {
    private ReportDtos() { }

    public record ScheduleEvent(Long id, String scheduleId, String shipBusinessId, String shipName,
                                String portBusinessId, String portName, String berthNo, String berthName,
                                LocalDateTime arrivalTime, LocalDateTime departureTime, String status) { }

    public record Summary(LocalDateTime asOf, long totalShips, long totalPorts, long totalBerths,
                          long activeUpcomingSchedules, long cancelledSchedules, String scheduleScope,
                          List<ScheduleEvent> upcomingArrivals, List<ScheduleEvent> upcomingDepartures) { }

    public record PortUtilization(Long portId, String portBusinessId, String portName, long berthCount,
                                  double totalBerthHours, double occupiedBerthHours,
                                  double utilizationPercent) { }

    public record Utilization(LocalDateTime from, LocalDateTime to, String scheduleScope,
                              double totalBerthHours, double occupiedBerthHours,
                              double utilizationPercent, List<PortUtilization> ports) { }
}
