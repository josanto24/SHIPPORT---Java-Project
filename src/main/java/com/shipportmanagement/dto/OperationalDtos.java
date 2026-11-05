package com.shipportmanagement.dto;

import java.time.LocalDateTime;
import java.util.List;

/** JSON contracts for the initial operational APIs. Responses deliberately omit entity relationships. */
public final class OperationalDtos {
    private OperationalDtos() { }

    public record ShipRequest(String shipId, String shipName, String registrationNumber,
                              String shipType, String country, Integer capacity, String status,
                              String username, String password) { }
    public record ShipResponse(Long id, String shipId, String shipName, String registrationNumber,
                               String shipType, String country, int capacity, String status) { }

    public record PortRequest(String portId, String portName, String location, String portCode,
                              String description, Integer numberOfBerths) { }
    public record PortResponse(Long id, String portId, String portName, String location,
                               String portCode, String description, int numberOfBerths,
                               int availableBerthsNextHour) { }

    /** portId is the Port entity's generated Long ID, not its business code. */
    public record BerthRequest(String berthId, String berthNo, String berthName, String status,
                               String assignedShipId, Integer capacity, Long portId) { }
    public record BerthResponse(Long id, String berthId, String berthNo, String berthName,
                                String status, String assignedShipId, int capacity,
                                Long portId, String portBusinessId, String portName) { }

    public record ScheduleRequest(Long shipId, Long portId, Long berthId,
                                  LocalDateTime arrivalTime, LocalDateTime departureTime,
                                  Long ownerUserId, String ownerUsername, String status) { }
    public record ScheduleResponse(Long id, String scheduleId, Long shipId, String shipBusinessId,
                                   String shipName, Long portId, String portBusinessId, String portName,
                                   Long berthId, String berthNo, String berthName,
                                   LocalDateTime arrivalTime, LocalDateTime departureTime,
                                   String status, Long ownerUserId, String ownerUsername) { }

    public record AllocationConflict(Long scheduleDatabaseId, String scheduleId,
                                     Long shipId, String shipBusinessId, String shipName,
                                     LocalDateTime arrivalTime, LocalDateTime departureTime) { }
    public record BerthAvailability(Long berthId, String berthNo, String berthName,
                                    boolean available, List<AllocationConflict> conflicts) { }
    public record AvailabilityResponse(Long portId, LocalDateTime arrivalTime,
                                       LocalDateTime departureTime, boolean anyAvailable,
                                       String message, List<BerthAvailability> berths) { }
    public record AllocationOptions(Long portId, String portBusinessId, String portName,
                                    List<ShipResponse> ships, List<BerthResponse> berths) { }
}
