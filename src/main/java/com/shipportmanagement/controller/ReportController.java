package com.shipportmanagement.controller;

import com.shipportmanagement.dto.OperationalDtos.AvailabilityResponse;
import com.shipportmanagement.dto.ReportDtos.Summary;
import com.shipportmanagement.dto.ReportDtos.Utilization;
import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.service.OperationalAuthorizationService;
import com.shipportmanagement.service.ReportService;
import com.shipportmanagement.service.ScheduleService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reports;
    private final ScheduleService schedules;
    private final OperationalAuthorizationService authorization;

    public ReportController(ReportService reports, ScheduleService schedules,
                            OperationalAuthorizationService authorization) {
        this.reports = reports;
        this.schedules = schedules;
        this.authorization = authorization;
    }

    @GetMapping("/summary")
    public Summary summary(HttpServletRequest request) {
        authorization.requireReadAccess(request);
        return reports.summary(isAdmin(request), username(request));
    }

    @GetMapping("/berth-utilization")
    public Utilization utilization(@RequestParam(required = false) String from,
                                   @RequestParam(required = false) String to,
                                   @RequestParam(required = false) String portId,
                                   HttpServletRequest request) {
        authorization.requireReadAccess(request);
        return reports.utilization(parseDateTime(from, "from"), parseDateTime(to, "to"),
                parsePortId(portId), isAdmin(request), username(request));
    }

    /** Availability reveals conflicts and remains ADMIN-only, consistent with the allocation endpoint. */
    @GetMapping("/berth-availability")
    public AvailabilityResponse berthAvailability(@RequestParam(required = false) String portId,
                                                   @RequestParam(required = false) String arrival,
                                                   @RequestParam(required = false) String departure,
                                                   HttpServletRequest request) {
        authorization.requireAdmin(request);
        Long selectedPort = parsePortId(portId);
        if (selectedPort == null) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "A portId is required for berth availability.");
        }
        return schedules.availability(selectedPort, parseDateTime(arrival, "arrival"),
                parseDateTime(departure, "departure"));
    }

    private LocalDateTime parseDateTime(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST,
                    "The '" + name + "' date/time is required in ISO local date-time format (for example 2030-01-01T08:00)." );
        }
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException exception) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST,
                    "The '" + name + "' value must use ISO local date-time format (for example 2030-01-01T08:00).");
        }
    }

    private Long parsePortId(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            long id = Long.parseLong(value);
            if (id <= 0) throw new NumberFormatException("Port IDs must be positive.");
            return id;
        } catch (NumberFormatException exception) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "portId must be a positive numeric database ID.");
        }
    }

    private boolean isAdmin(HttpServletRequest request) {
        return "ADMIN".equals(request.getSession(false).getAttribute("role"));
    }

    private String username(HttpServletRequest request) {
        return (String) request.getSession(false).getAttribute("username");
    }
}
