package com.shipportmanagement.service;

import com.shipportmanagement.dto.ReportDtos.PortUtilization;
import com.shipportmanagement.dto.ReportDtos.ScheduleEvent;
import com.shipportmanagement.dto.ReportDtos.Summary;
import com.shipportmanagement.dto.ReportDtos.Utilization;
import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.model.Berth;
import com.shipportmanagement.model.Port;
import com.shipportmanagement.model.Schedule;
import com.shipportmanagement.repository.BerthRepository;
import com.shipportmanagement.repository.PortRepository;
import com.shipportmanagement.repository.ScheduleRepository;
import com.shipportmanagement.repository.ShipRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportService {
    private static final int UPCOMING_EVENT_LIMIT = 10;

    private final ShipRepository ships;
    private final PortRepository ports;
    private final BerthRepository berths;
    private final ScheduleRepository schedules;

    public ReportService(ShipRepository ships, PortRepository ports, BerthRepository berths,
                         ScheduleRepository schedules) {
        this.ships = ships;
        this.ports = ports;
        this.berths = berths;
        this.schedules = schedules;
    }

    public Summary summary(boolean admin, String username) {
        LocalDateTime now = LocalDateTime.now();
        List<Schedule> visibleSchedules = visibleSchedules(admin, username);
        List<Schedule> valid = visibleSchedules.stream().filter(this::hasValidInterval).toList();
        List<Schedule> activeUpcoming = valid.stream()
                .filter(schedule -> isAllocation(schedule) && schedule.getDepartureTime().isAfter(now))
                .toList();
        long cancelled = visibleSchedules.stream().filter(this::isCancelled).count();
        List<ScheduleEvent> arrivals = valid.stream()
                .filter(schedule -> !isTerminal(schedule) && !schedule.getArrivalTime().isBefore(now))
                .sorted(Comparator.comparing(Schedule::getArrivalTime))
                .limit(UPCOMING_EVENT_LIMIT).map(this::toEvent).toList();
        List<ScheduleEvent> departures = activeUpcoming.stream()
                .sorted(Comparator.comparing(Schedule::getDepartureTime))
                .limit(UPCOMING_EVENT_LIMIT).map(this::toEvent).toList();

        return new Summary(now, ships.count(), ports.count(), berths.count(), activeUpcoming.size(), cancelled,
                scope(admin, username), arrivals, departures);
    }

    public Utilization utilization(LocalDateTime from, LocalDateTime to, Long portId,
                                   boolean admin, String username) {
        validateRange(from, to);
        if (portId != null && !ports.existsById(portId)) {
            throw new OperationalApiException(HttpStatus.NOT_FOUND, "Port not found.");
        }

        List<Port> selectedPorts = ports.findAll().stream()
                .filter(port -> portId == null || portId.equals(port.getId())).toList();
        List<Berth> selectedBerths = berths.findAll().stream()
                .filter(berth -> berth.getPort() != null)
                .filter(berth -> portId == null || portId.equals(berth.getPort().getId()))
                .toList();
        double periodHours = secondsBetween(from, to) / 3600.0;

        Map<Long, List<Interval>> bookedByBerth = new HashMap<>();
        for (Schedule schedule : visibleSchedules(admin, username)) {
            if (!isAllocation(schedule) || !hasValidInterval(schedule) || schedule.getBerth() == null) continue;
            LocalDateTime start = schedule.getArrivalTime().isAfter(from) ? schedule.getArrivalTime() : from;
            LocalDateTime end = schedule.getDepartureTime().isBefore(to) ? schedule.getDepartureTime() : to;
            if (!start.isBefore(end)) continue;
            Long berthId = schedule.getBerth().getId();
            bookedByBerth.computeIfAbsent(berthId, ignored -> new ArrayList<>()).add(new Interval(start, end));
        }

        List<PortUtilization> portRows = new ArrayList<>();
        double totalBerthHours = 0;
        double occupiedBerthHours = 0;
        for (Port port : selectedPorts) {
            List<Berth> portBerths = selectedBerths.stream()
                    .filter(berth -> port.getId().equals(berth.getPort().getId())).toList();
            double portTotal = portBerths.size() * periodHours;
            double portOccupied = portBerths.stream()
                    .mapToDouble(berth -> unionHours(bookedByBerth.getOrDefault(berth.getId(), List.of())))
                    .sum();
            totalBerthHours += portTotal;
            occupiedBerthHours += portOccupied;
            portRows.add(new PortUtilization(port.getId(), port.getPortId(), port.getPortName(),
                    portBerths.size(), round(portTotal), round(portOccupied), percentage(portOccupied, portTotal)));
        }

        return new Utilization(from, to, scope(admin, username), round(totalBerthHours),
                round(occupiedBerthHours), percentage(occupiedBerthHours, totalBerthHours), portRows);
    }

    private List<Schedule> visibleSchedules(boolean admin, String username) {
        if (admin) return schedules.findAll();
        if (username == null || username.isBlank()) return List.of();
        return schedules.findByOwnerUser_UsernameIgnoreCase(username);
    }

    private String scope(boolean admin, String username) {
        return admin ? "All schedules" : "Schedules assigned to " + (username == null ? "current user" : username);
    }

    private boolean hasValidInterval(Schedule schedule) {
        return schedule.getArrivalTime() != null && schedule.getDepartureTime() != null
                && schedule.getArrivalTime().isBefore(schedule.getDepartureTime());
    }

    private boolean isCancelled(Schedule schedule) {
        return "cancelled".equalsIgnoreCase(schedule.getStatus());
    }

    private boolean isTerminal(Schedule schedule) {
        return isCancelled(schedule) || "rejected".equalsIgnoreCase(schedule.getStatus());
    }

    private boolean isAllocation(Schedule schedule) {
        return !isTerminal(schedule) && !"pending".equalsIgnoreCase(schedule.getStatus());
    }

    private ScheduleEvent toEvent(Schedule schedule) {
        return new ScheduleEvent(schedule.getId(), schedule.getScheduleId(), schedule.getShipId(),
                schedule.getShip() == null ? null : schedule.getShip().getShipName(),
                schedule.getPortId(), schedule.getPort() == null ? null : schedule.getPort().getPortName(),
                schedule.getBerth() == null ? null : schedule.getBerth().getBerthNo(),
                schedule.getBerth() == null ? null : schedule.getBerth().getBerthName(),
                schedule.getArrivalTime(), schedule.getDepartureTime(), schedule.getStatus());
    }

    private void validateRange(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Both 'from' and 'to' date/time values are required.");
        }
        if (!from.isBefore(to)) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "The report start date/time must be before the end date/time.");
        }
    }

    private double unionHours(List<Interval> intervals) {
        if (intervals.isEmpty()) return 0;
        List<Interval> sorted = intervals.stream().sorted(Comparator.comparing(Interval::start)).toList();
        LocalDateTime start = sorted.get(0).start();
        LocalDateTime end = sorted.get(0).end();
        double seconds = 0;
        for (int i = 1; i < sorted.size(); i++) {
            Interval next = sorted.get(i);
            if (!next.start().isAfter(end)) {
                if (next.end().isAfter(end)) end = next.end();
            } else {
                seconds += secondsBetween(start, end);
                start = next.start();
                end = next.end();
            }
        }
        seconds += secondsBetween(start, end);
        return seconds / 3600.0;
    }

    private double secondsBetween(LocalDateTime from, LocalDateTime to) {
        return Duration.between(from, to).getSeconds();
    }

    private double percentage(double occupied, double total) {
        return total <= 0 ? 0 : round((occupied / total) * 100);
    }

    private double round(double value) { return Math.round(value * 100.0) / 100.0; }

    private record Interval(LocalDateTime start, LocalDateTime end) { }
}
