package com.shipportmanagement.service;

import com.shipportmanagement.dto.OperationalDtos.BerthRequest;
import com.shipportmanagement.dto.OperationalDtos.BerthResponse;
import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.model.Berth;
import com.shipportmanagement.model.Port;
import com.shipportmanagement.repository.BerthRepository;
import com.shipportmanagement.repository.PortRepository;
import com.shipportmanagement.repository.ScheduleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class BerthService {
    private final BerthRepository berths;
    private final PortRepository ports;
    private final ScheduleRepository schedules;

    public BerthService(BerthRepository berths, PortRepository ports, ScheduleRepository schedules) {
        this.berths = berths;
        this.ports = ports;
        this.schedules = schedules;
    }

    public BerthResponse create(BerthRequest request) {
        validate(request);
        requireUnique(request.berthId(), null);
        Berth berth = new Berth();
        apply(berth, request);
        return toResponse(berths.save(berth));
    }

    @Transactional(readOnly = true)
    public List<BerthResponse> list(String query, Long portId) {
        return berths.findAll().stream()
                .filter(berth -> portId == null || (berth.getPort() != null && portId.equals(berth.getPort().getId())))
                .filter(berth -> matches(query, berth.getBerthId(), berth.getBerthNo(), berth.getBerthName(), berth.getStatus(), berth.getAssignedShipId(),
                        berth.getPort() == null ? null : berth.getPort().getPortName(), berth.getPort() == null ? null : berth.getPort().getPortId()))
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BerthResponse get(Long id) { return toResponse(find(id)); }

    public BerthResponse update(Long id, BerthRequest request) {
        validate(request);
        Berth berth = find(id);
        requireUnique(request.berthId(), id);
        apply(berth, request);
        return toResponse(berths.save(berth));
    }

    public void delete(Long id) {
        Berth berth = find(id);
        if (schedules.existsByBerth_Id(id)) throw new OperationalApiException(HttpStatus.CONFLICT, "This berth is referenced by schedules and cannot be deleted.");
        berths.delete(berth);
    }

    private Berth find(Long id) { return berths.findById(id).orElseThrow(() -> new OperationalApiException(HttpStatus.NOT_FOUND, "Berth not found.")); }

    private void validate(BerthRequest request) {
        if (request == null || clean(request.berthId()) == null || clean(request.berthName()) == null || request.portId() == null) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Berth ID, berth name, and port ID are required.");
        }
        if (request.capacity() != null && request.capacity() < 0) throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Berth capacity cannot be negative.");
    }

    private void requireUnique(String berthId, Long currentId) {
        boolean duplicate = currentId == null ? berths.existsByBerthIdIgnoreCase(berthId) : berths.existsByBerthIdIgnoreCaseAndIdNot(berthId, currentId);
        if (duplicate) throw new OperationalApiException(HttpStatus.CONFLICT, "Berth ID is already in use.");
    }

    private void apply(Berth berth, BerthRequest request) {
        Port port = ports.findById(request.portId()).orElseThrow(() -> new OperationalApiException(HttpStatus.BAD_REQUEST, "The selected port does not exist."));
        berth.setBerthId(clean(request.berthId()));
        berth.setBerthNo(clean(request.berthNo()) == null ? clean(request.berthId()) : clean(request.berthNo()));
        berth.setBerthName(clean(request.berthName()));
        berth.setStatus(clean(request.status()) == null ? "Available" : clean(request.status()));
        berth.setAssignedShipId(clean(request.assignedShipId()));
        berth.setCapacity(request.capacity() == null ? 1 : request.capacity());
        berth.setPort(port);
    }

    private BerthResponse toResponse(Berth berth) {
        Port port = berth.getPort();
        return new BerthResponse(berth.getId(), berth.getBerthId(), berth.getBerthNo(), berth.getBerthName(), berth.getStatus(),
                berth.getAssignedShipId(), berth.getCapacity(), port == null ? null : port.getId(),
                port == null ? null : port.getPortId(), port == null ? null : port.getPortName());
    }

    private boolean matches(String query, String... values) {
        if (clean(query) == null) return true;
        String term = query.trim().toLowerCase(Locale.ROOT);
        for (String value : values) if (value != null && value.toLowerCase(Locale.ROOT).contains(term)) return true;
        return false;
    }

    private String clean(String value) { return value == null ? null : value.trim(); }
}
