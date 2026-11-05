package com.shipportmanagement.controller;

import com.shipportmanagement.dto.OperationalDtos.AllocationOptions;
import com.shipportmanagement.dto.OperationalDtos.AvailabilityResponse;
import com.shipportmanagement.dto.OperationalDtos.BerthAvailability;
import com.shipportmanagement.dto.OperationalDtos.ScheduleRequest;
import com.shipportmanagement.dto.OperationalDtos.ScheduleResponse;
import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.service.OperationalAuthorizationService;
import com.shipportmanagement.service.ScheduleService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.shipportmanagement.model.User;
import com.shipportmanagement.repository.UserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
public class ScheduleController {
    private final ScheduleService schedules;
    private final OperationalAuthorizationService authorization;
    private final UserRepository users;

    public ScheduleController(ScheduleService schedules, OperationalAuthorizationService authorization, UserRepository users) {
        this.schedules = schedules;
        this.authorization = authorization;
        this.users = users;
    }

    @GetMapping("/api/requests")
    public List<ScheduleResponse> pendingRequests(HttpServletRequest request) {
        authorization.requireAdmin(request);
        return schedules.pendingRequests();
    }

    @PostMapping("/api/requests")
    public ResponseEntity<ScheduleResponse> requestEntry(@RequestBody EntryRequest body, HttpServletRequest request) {
        authorization.requireReadAccess(request);
        if (isAdmin(request)) throw new OperationalApiException(HttpStatus.FORBIDDEN, "Ship accounts only can request port entry.");
        String username = (String) request.getSession(false).getAttribute("username");
        User user = users.findByUsernameIgnoreCase(username).orElseThrow(() -> new OperationalApiException(HttpStatus.UNAUTHORIZED, "Please sign in again."));
        return ResponseEntity.status(HttpStatus.CREATED).body(schedules.createEntryRequest(user.getId(), body.arrivalTime(), body.departureTime(), body.portId()));
    }

    @PostMapping("/api/requests/{id}/assign")
    public ScheduleResponse assignRequest(@PathVariable Long id, @RequestBody AssignRequest body, HttpServletRequest request) {
        authorization.requireAdmin(request);
        return schedules.approveRequest(id, body.berthId());
    }

    @PostMapping("/api/requests/{id}/reject")
    public ScheduleResponse rejectRequest(@PathVariable Long id, HttpServletRequest request) {
        authorization.requireAdmin(request);
        return schedules.rejectRequest(id);
    }

    public record EntryRequest(Long portId, LocalDateTime arrivalTime, LocalDateTime departureTime) { }
    public record AssignRequest(Long berthId) { }

    @GetMapping("/api/schedules")
    public List<ScheduleResponse> list(@RequestParam(required = false) Long portId,
                                       @RequestParam(required = false) Long shipId,
                                       @RequestParam(required = false) Long berthId,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                       HttpServletRequest request) {
        authorization.requireReadAccess(request);
        boolean admin = isAdmin(request);
        String username = (String) request.getSession(false).getAttribute("username");
        return schedules.list(portId, shipId, berthId, date, admin, username);
    }

    @GetMapping("/api/schedules/{id}")
    public ScheduleResponse get(@PathVariable Long id, HttpServletRequest request) {
        authorization.requireReadAccess(request);
        boolean admin = isAdmin(request);
        String username = (String) request.getSession(false).getAttribute("username");
        return schedules.get(id, admin, username);
    }

    @PostMapping("/api/schedules")
    public ResponseEntity<ScheduleResponse> create(@RequestBody ScheduleRequest body, HttpServletRequest request) {
        authorization.requireAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(schedules.create(body));
    }

    @PutMapping("/api/schedules/{id}")
    public ScheduleResponse update(@PathVariable Long id, @RequestBody ScheduleRequest body,
                                   HttpServletRequest request) {
        authorization.requireAdmin(request);
        return schedules.update(id, body);
    }

    /** Cancels while retaining the schedule record for history; cancelled rows no longer block availability. */
    @DeleteMapping("/api/schedules/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id, HttpServletRequest request) {
        authorization.requireAdmin(request);
        schedules.cancel(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/berths/availability")
    public AvailabilityResponse availability(@RequestParam Long portId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime arrival,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime departure,
            HttpServletRequest request) {
        authorization.requireReadAccess(request);
        AvailabilityResponse result = schedules.availability(portId, arrival, departure);
        if ("ADMIN".equals(request.getSession(false).getAttribute("role"))) return result;
        // Ship users can see whether a berth is free without receiving other ships' booking details.
        List<BerthAvailability> safeBerths = result.berths().stream()
                .map(berth -> new BerthAvailability(berth.berthId(), berth.berthNo(), berth.berthName(),
                        berth.available(), List.of()))
                .toList();
        return new AvailabilityResponse(result.portId(), result.arrivalTime(), result.departureTime(),
                result.anyAvailable(), result.message(), safeBerths);
    }

    @GetMapping("/api/ports/{portId}/allocation-options")
    public AllocationOptions allocationOptions(@PathVariable Long portId, HttpServletRequest request) {
        authorization.requireAdmin(request);
        return schedules.allocationOptions(portId);
    }

    private boolean isAdmin(HttpServletRequest request) {
        String role = (String) request.getSession(false).getAttribute("role");
        if (!"ADMIN".equals(role) && !"USER".equals(role)) {
            throw new OperationalApiException(HttpStatus.UNAUTHORIZED, "Please sign in to access schedules.");
        }
        return "ADMIN".equals(role);
    }
}
