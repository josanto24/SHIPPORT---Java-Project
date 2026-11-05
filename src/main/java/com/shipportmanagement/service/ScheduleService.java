package com.shipportmanagement.service;

import com.shipportmanagement.dto.OperationalDtos.AllocationConflict;
import com.shipportmanagement.dto.OperationalDtos.AllocationOptions;
import com.shipportmanagement.dto.OperationalDtos.AvailabilityResponse;
import com.shipportmanagement.dto.OperationalDtos.BerthAvailability;
import com.shipportmanagement.dto.OperationalDtos.BerthResponse;
import com.shipportmanagement.dto.OperationalDtos.PortResponse;
import com.shipportmanagement.dto.OperationalDtos.ScheduleRequest;
import com.shipportmanagement.dto.OperationalDtos.ScheduleResponse;
import com.shipportmanagement.dto.OperationalDtos.ShipResponse;
import com.shipportmanagement.exception.AllocationConflictException;
import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.model.Berth;
import com.shipportmanagement.model.Port;
import com.shipportmanagement.model.Schedule;
import com.shipportmanagement.model.Ship;
import com.shipportmanagement.model.User;
import com.shipportmanagement.model.UserRole;
import com.shipportmanagement.repository.BerthRepository;
import com.shipportmanagement.repository.PortRepository;
import com.shipportmanagement.repository.ScheduleRepository;
import com.shipportmanagement.repository.ShipRepository;
import com.shipportmanagement.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;

@Service
@Transactional
public class ScheduleService {
    private final ScheduleRepository schedules;
    private final ShipRepository ships;
    private final PortRepository ports;
    private final BerthRepository berths;
    private final UserRepository users;
    private final ShipService shipService;
    private final PortService portService;
    private final BerthService berthService;

    public ScheduleService(ScheduleRepository schedules, ShipRepository ships, PortRepository ports,
                           BerthRepository berths, UserRepository users, ShipService shipService,
                           PortService portService, BerthService berthService) {
        this.schedules = schedules;
        this.ships = ships;
        this.ports = ports;
        this.berths = berths;
        this.users = users;
        this.shipService = shipService;
        this.portService = portService;
        this.berthService = berthService;
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> list(Long portId, Long shipId, Long berthId, LocalDate date,
                                       boolean administrator, String username) {
        Predicate<Schedule> filter = schedule -> (portId == null || portId.equals(idOf(schedule.getPort())))
                && (shipId == null || shipId.equals(idOf(schedule.getShip())))
                && (berthId == null || berthId.equals(idOf(schedule.getBerth())))
                && (date == null || (schedule.getArrivalTime() != null && date.equals(schedule.getArrivalTime().toLocalDate())));
        return schedules.findAll().stream()
                .filter(schedule -> administrator || ownedBy(schedule, username))
                .filter(filter)
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ScheduleResponse get(Long id, boolean administrator, String username) {
        Schedule schedule = schedules.findById(id)
                .orElseThrow(() -> new OperationalApiException(HttpStatus.NOT_FOUND, "Schedule not found."));
        if (!administrator && !ownedBy(schedule, username)) {
            throw new OperationalApiException(HttpStatus.NOT_FOUND, "Schedule not found.");
        }
        return toResponse(schedule);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ScheduleResponse create(ScheduleRequest request) {
        validateRequest(request);
        Ship ship = lockShip(request.shipId());
        ensureShipAvailable(ship.getId(), request.arrivalTime(), request.departureTime(), null);
        Port port = findPort(request.portId());
        Berth berth = lockBerth(request.berthId());
        validateBerthPort(berth, port);
        User owner = findOwner(request.ownerUserId(), request.ownerUsername());
        ensureAvailable(berth, request.arrivalTime(), request.departureTime(), null);

        Schedule schedule = new Schedule();
        schedule.setScheduleId("SCH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        apply(schedule, ship, port, berth, owner, request);
        return toResponse(schedules.saveAndFlush(schedule));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ScheduleResponse createEntryRequest(Long userId, LocalDateTime arrival, LocalDateTime departure, Long portId) {
        validateInterval(arrival, departure);
        if (arrival.isBefore(LocalDateTime.now())) throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Expected arrival must be in the future.");
        if (portId == null) throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Select a registered port.");
        User owner = users.findById(userId).orElseThrow(() -> new OperationalApiException(HttpStatus.UNAUTHORIZED, "Please sign in again."));
        if (owner.getRole() != UserRole.USER || owner.getShip() == null) {
            throw new OperationalApiException(HttpStatus.FORBIDDEN, "This account is not linked to a ship.");
        }
        Port port = findPort(portId);
        Ship ship = lockShip(owner.getShip().getId());
        ensureShipAvailable(ship.getId(), arrival, departure, null);
        Schedule request = new Schedule();
        request.setScheduleId("REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        request.setShip(ship);
        request.setShipId(ship.getShipId());
        request.setPort(port);
        request.setPortId(port.getPortId());
        request.setOwnerUser(owner);
        request.setArrivalTime(arrival);
        request.setDepartureTime(departure);
        request.setStatus("PENDING");
        return toResponse(schedules.saveAndFlush(request));
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> pendingRequests() {
        return schedules.findAll().stream().filter(item -> "PENDING".equalsIgnoreCase(item.getStatus()))
                .map(this::toResponse).toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ScheduleResponse approveRequest(Long requestId, Long berthId) {
        if (berthId == null) throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Choose a berth for this request.");
        Schedule request = schedules.findById(requestId)
                .orElseThrow(() -> new OperationalApiException(HttpStatus.NOT_FOUND, "Entry request not found."));
        if (!"PENDING".equalsIgnoreCase(request.getStatus())) throw new OperationalApiException(HttpStatus.CONFLICT, "Only pending requests can be assigned.");
        if (request.getShip() == null) throw new OperationalApiException(HttpStatus.CONFLICT, "This entry request is missing its ship association.");
        Ship ship = lockShip(request.getShip().getId());
        ensureShipAvailable(ship.getId(), request.getArrivalTime(), request.getDepartureTime(), requestId);
        Berth berth = lockBerth(berthId);
        validateBerthPort(berth, request.getPort());
        ensureAvailable(berth, request.getArrivalTime(), request.getDepartureTime(), requestId);
        request.setBerth(berth);
        request.setStatus("CONFIRMED");
        return toResponse(schedules.saveAndFlush(request));
    }

    public ScheduleResponse rejectRequest(Long requestId) {
        Schedule request = schedules.findById(requestId)
                .orElseThrow(() -> new OperationalApiException(HttpStatus.NOT_FOUND, "Entry request not found."));
        if (!"PENDING".equalsIgnoreCase(request.getStatus())) throw new OperationalApiException(HttpStatus.CONFLICT, "Only pending requests can be rejected.");
        request.setStatus("REJECTED");
        return toResponse(schedules.saveAndFlush(request));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ScheduleResponse update(Long id, ScheduleRequest request) {
        validateRequest(request);
        Schedule schedule = schedules.findById(id)
                .orElseThrow(() -> new OperationalApiException(HttpStatus.NOT_FOUND, "Schedule not found."));
        if ("Cancelled".equalsIgnoreCase(schedule.getStatus())) {
            throw new OperationalApiException(HttpStatus.CONFLICT, "Cancelled schedules cannot be edited; create a new schedule instead.");
        }
        Long currentShipId = schedule.getShip() == null ? null : schedule.getShip().getId();
        Ship ship = lockShipsInOrder(currentShipId, request.shipId());
        ensureShipAvailable(ship.getId(), request.arrivalTime(), request.departureTime(), id);
        Port port = findPort(request.portId());
        Berth berth = lockBerth(request.berthId());
        validateBerthPort(berth, port);
        boolean ownerSupplied = request.ownerUserId() != null || (request.ownerUsername() != null && !request.ownerUsername().isBlank());
        User owner = ownerSupplied ? findOwner(request.ownerUserId(), request.ownerUsername()) : schedule.getOwnerUser();
        ensureAvailable(berth, request.arrivalTime(), request.departureTime(), id);
        apply(schedule, ship, port, berth, owner, request);
        return toResponse(schedules.saveAndFlush(schedule));
    }

    /** DELETE is a soft cancellation so the audit record remains while it stops blocking availability. */
    public void cancel(Long id) {
        Schedule schedule = schedules.findById(id)
                .orElseThrow(() -> new OperationalApiException(HttpStatus.NOT_FOUND, "Schedule not found."));
        schedule.setStatus("Cancelled");
        schedules.save(schedule);
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse availability(Long portId, LocalDateTime arrival, LocalDateTime departure) {
        validateInterval(arrival, departure);
        Port port = findPort(portId);
        List<BerthAvailability> results = berths.findAll().stream()
                .filter(berth -> berth.getPort() != null && portId.equals(berth.getPort().getId()))
                .map(berth -> {
                    List<AllocationConflict> conflicts = schedules.findOverlappingAllocations(
                                    berth.getId(), arrival, departure, null).stream()
                            .map(this::toConflict).toList();
                    return new BerthAvailability(berth.getId(), berth.getBerthNo(), berth.getBerthName(),
                            conflicts.isEmpty(), conflicts);
                }).toList();
        boolean anyAvailable = results.stream().anyMatch(BerthAvailability::available);
        return new AvailabilityResponse(port.getId(), arrival, departure, anyAvailable,
                anyAvailable ? null : "No berth is available for the entire requested period.", results);
    }

    @Transactional(readOnly = true)
    public AllocationOptions allocationOptions(Long portId) {
        PortResponse port = portService.get(portId);
        List<ShipResponse> availableShips = shipService.list(null);
        List<Long> expectedShipIds = schedules.findScheduledShipIdsForPort(portId, LocalDateTime.now());
        if (!expectedShipIds.isEmpty()) {
            availableShips = availableShips.stream()
                    .filter(ship -> expectedShipIds.contains(ship.id()))
                    .toList();
        }
        List<BerthResponse> portBerths = berthService.list(null, portId);
        return new AllocationOptions(port.id(), port.portId(), port.portName(), availableShips, portBerths);
    }

    private void validateRequest(ScheduleRequest request) {
        if (request == null || request.shipId() == null || request.portId() == null || request.berthId() == null) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Ship ID, port ID, and berth ID are required.");
        }
        validateInterval(request.arrivalTime(), request.departureTime());
        if (request.status() != null && !request.status().isBlank()
                && !List.of("Scheduled", "Arrived", "Delayed", "CONFIRMED").contains(canonicalStatus(request.status()))) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Schedule status must be Scheduled, Arrived, Delayed, or CONFIRMED.");
        }
    }

    private void validateInterval(LocalDateTime arrival, LocalDateTime departure) {
        if (arrival == null || departure == null) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Arrival and departure date/time are required.");
        }
        if (!arrival.isBefore(departure)) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Arrival must be strictly before departure.");
        }
    }

    private Ship lockShip(Long id) {
        return ships.findByIdForUpdate(id).orElseThrow(() -> new OperationalApiException(HttpStatus.BAD_REQUEST, "The selected ship does not exist."));
    }

    /** Every schedule mutation locks ship rows in ascending ID order before locking a berth. */
    private Ship lockShipsInOrder(Long currentShipId, Long requestedShipId) {
        Long first = currentShipId == null ? requestedShipId
                : requestedShipId == null ? currentShipId : Math.min(currentShipId, requestedShipId);
        Long second = currentShipId == null || requestedShipId == null || currentShipId.equals(requestedShipId)
                ? null : Math.max(currentShipId, requestedShipId);
        Ship firstShip = lockShip(first);
        Ship requestedShip = firstShip.getId().equals(requestedShipId) ? firstShip : null;
        if (second != null) {
            Ship secondShip = lockShip(second);
            if (second.equals(requestedShipId)) requestedShip = secondShip;
        }
        return requestedShip;
    }

    private void ensureShipAvailable(Long shipId, LocalDateTime arrival, LocalDateTime departure, Long excludeId) {
        if (ScheduleConflictPolicy.hasOverlap(schedules.findByShip_Id(shipId), shipId,
                arrival, departure, excludeId)) {
            throw new OperationalApiException(HttpStatus.CONFLICT, "This ship already has an overlapping booking.");
        }
    }

    private Port findPort(Long id) {
        return ports.findById(id).orElseThrow(() -> new OperationalApiException(HttpStatus.BAD_REQUEST, "The selected port does not exist."));
    }

    private Berth lockBerth(Long id) {
        return berths.findByIdForUpdate(id).orElseThrow(() -> new OperationalApiException(HttpStatus.BAD_REQUEST, "The selected berth does not exist."));
    }

    private User findOwner(Long userId, String username) {
        if (userId != null && username != null && !username.isBlank()) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Specify the schedule owner by user ID or username, not both.");
        }
        if (userId == null && (username == null || username.isBlank())) return null;
        User owner = userId != null
                ? users.findById(userId).orElseThrow(() -> new OperationalApiException(HttpStatus.BAD_REQUEST, "The selected schedule owner does not exist."))
                : users.findByUsernameIgnoreCase(username.trim()).orElseThrow(() -> new OperationalApiException(HttpStatus.BAD_REQUEST, "The selected schedule owner does not exist."));
        if (owner.getRole() != UserRole.USER) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Schedules can only be assigned to a USER account.");
        }
        return owner;
    }

    private void validateBerthPort(Berth berth, Port port) {
        if (berth.getPort() == null || !port.getId().equals(berth.getPort().getId())) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "The selected berth does not belong to the selected port.");
        }
    }

    private void ensureAvailable(Berth berth, LocalDateTime arrival, LocalDateTime departure, Long excludeId) {
        List<AllocationConflict> conflicts = schedules.findOverlappingAllocations(
                        berth.getId(), arrival, departure, excludeId).stream()
                .map(this::toConflict).toList();
        if (!conflicts.isEmpty()) throw new AllocationConflictException(conflicts);
    }

    private void apply(Schedule schedule, Ship ship, Port port, Berth berth, User owner, ScheduleRequest request) {
        if (owner != null && owner.getShip() != null && !owner.getShip().getId().equals(ship.getId())) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "The selected USER account is linked to a different ship.");
        }
        schedule.setShip(ship);
        schedule.setShipId(ship.getShipId());
        schedule.setPort(port);
        schedule.setPortId(port.getPortId());
        schedule.setBerth(berth);
        schedule.setArrivalTime(request.arrivalTime());
        schedule.setDepartureTime(request.departureTime());
        schedule.setOwnerUser(owner);
        if (request.status() != null && !request.status().isBlank()) schedule.setStatus(canonicalStatus(request.status()));
        else if (schedule.getStatus() == null || schedule.getStatus().isBlank() || "Cancelled".equalsIgnoreCase(schedule.getStatus())) schedule.setStatus("Scheduled");
    }

    private ScheduleResponse toResponse(Schedule schedule) {
        Ship ship = schedule.getShip();
        Port port = schedule.getPort();
        Berth berth = schedule.getBerth();
        User owner = schedule.getOwnerUser();
        return new ScheduleResponse(schedule.getId(), schedule.getScheduleId(), idOf(ship),
                ship == null ? schedule.getShipId() : ship.getShipId(), ship == null ? null : ship.getShipName(),
                idOf(port), port == null ? schedule.getPortId() : port.getPortId(), port == null ? null : port.getPortName(),
                idOf(berth), berth == null ? null : berth.getBerthNo(), berth == null ? null : berth.getBerthName(),
                schedule.getArrivalTime(), schedule.getDepartureTime(), schedule.getStatus(),
                owner == null ? null : owner.getId(), owner == null ? null : owner.getUsername());
    }

    private AllocationConflict toConflict(Schedule schedule) {
        Ship ship = schedule.getShip();
        return new AllocationConflict(schedule.getId(), schedule.getScheduleId(), idOf(ship),
                ship == null ? schedule.getShipId() : ship.getShipId(),
                ship == null ? null : ship.getShipName(), schedule.getArrivalTime(), schedule.getDepartureTime());
    }

    private boolean ownedBy(Schedule schedule, String username) {
        if (schedule.getOwnerUser() == null || username == null
                || !username.equalsIgnoreCase(schedule.getOwnerUser().getUsername())) return false;
        Ship linkedShip = schedule.getOwnerUser().getShip();
        return linkedShip == null || (schedule.getShip() != null && linkedShip.getId().equals(schedule.getShip().getId()));
    }

    private Long idOf(Object entity) {
        if (entity instanceof Ship value) return value.getId();
        if (entity instanceof Port value) return value.getId();
        if (entity instanceof Berth value) return value.getId();
        return null;
    }

    private String canonicalStatus(String status) {
        return switch (status.trim().toLowerCase(Locale.ROOT)) {
            case "scheduled" -> "Scheduled";
            case "arrived" -> "Arrived";
            case "delayed" -> "Delayed";
            case "confirmed" -> "CONFIRMED";
            default -> status.trim();
        };
    }
}
