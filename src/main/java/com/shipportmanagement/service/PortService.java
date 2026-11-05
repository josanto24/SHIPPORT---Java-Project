package com.shipportmanagement.service;

import com.shipportmanagement.dto.OperationalDtos.PortRequest;
import com.shipportmanagement.dto.OperationalDtos.PortResponse;
import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.model.Port;
import com.shipportmanagement.model.Berth;
import com.shipportmanagement.repository.BerthRepository;
import com.shipportmanagement.repository.PortRepository;
import com.shipportmanagement.repository.ScheduleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class PortService {
    private final PortRepository ports;
    private final BerthRepository berths;
    private final ScheduleRepository schedules;

    public PortService(PortRepository ports, BerthRepository berths, ScheduleRepository schedules) {
        this.ports = ports;
        this.berths = berths;
        this.schedules = schedules;
    }

    public PortResponse create(PortRequest request) {
        validate(request);
        String code = clean(request.portCode());
        if (code == null) code = clean(request.portId());
        requireUnique(request.portId(), code, null);
        Port port = new Port();
        apply(port, request, code);
        port = ports.saveAndFlush(port);
        int count = request.numberOfBerths() == null ? 0 : request.numberOfBerths();
        for (int index = 1; index <= count; index++) {
            String berthId = String.format(Locale.ROOT, "%s-B%03d", port.getPortId(), index);
            if (berths.existsByBerthIdIgnoreCase(berthId)) {
                throw new OperationalApiException(HttpStatus.CONFLICT, "Generated berth ID " + berthId + " is already in use.");
            }
            Berth berth = new Berth(berthId, "Berth " + index, "Available", null);
            berth.setBerthNo(berthId);
            berth.setPort(port);
            berths.save(berth);
        }
        return toResponse(port);
    }

    @Transactional(readOnly = true)
    public List<PortResponse> list(String query) {
        return ports.findAll().stream()
                .filter(port -> matches(query, port.getPortId(), port.getPortName(), port.getLocation(), port.getPortCode(), port.getDescription()))
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PortResponse get(Long id) { return toResponse(find(id)); }

    public PortResponse update(Long id, PortRequest request) {
        validate(request);
        Port port = find(id);
        String code = clean(request.portCode());
        if (code == null) code = clean(request.portId());
        requireUnique(request.portId(), code, id);
        apply(port, request, code);
        port.setNumberOfBerths(berths.findByPort_Id(id).size());
        return toResponse(ports.save(port));
    }

    public void delete(Long id) {
        Port port = find(id);
        if (berths.existsByPort_Id(id) || schedules.existsByPort_Id(id)) {
            throw new OperationalApiException(HttpStatus.CONFLICT, "This port is referenced by berths or schedules and cannot be deleted.");
        }
        ports.delete(port);
    }

    private Port find(Long id) { return ports.findById(id).orElseThrow(() -> new OperationalApiException(HttpStatus.NOT_FOUND, "Port not found.")); }

    private void validate(PortRequest request) {
        if (request == null || clean(request.portId()) == null || clean(request.portName()) == null) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Port ID and port name are required.");
        }
        if (request.numberOfBerths() != null && request.numberOfBerths() < 0) throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Number of berths cannot be negative.");
    }

    private void requireUnique(String portId, String code, Long currentId) {
        boolean duplicateId = currentId == null ? ports.existsByPortIdIgnoreCase(portId) : ports.existsByPortIdIgnoreCaseAndIdNot(portId, currentId);
        boolean duplicateCode = currentId == null ? ports.existsByPortCodeIgnoreCase(code) : ports.existsByPortCodeIgnoreCaseAndIdNot(code, currentId);
        if (duplicateId || duplicateCode) throw new OperationalApiException(HttpStatus.CONFLICT, "Port ID or port code is already in use.");
    }

    private void apply(Port port, PortRequest request, String code) {
        port.setPortId(clean(request.portId()));
        port.setPortName(clean(request.portName()));
        port.setLocation(clean(request.location()));
        port.setPortCode(code);
        port.setDescription(clean(request.description()));
        port.setNumberOfBerths(request.numberOfBerths() == null ? 0 : request.numberOfBerths());
    }

    private PortResponse toResponse(Port port) {
        LocalDateTime now = LocalDateTime.now();
        int total = berths.findByPort_Id(port.getId()).size();
        int available = (int) berths.findByPort_Id(port.getId()).stream()
                .filter(berth -> schedules.findOverlappingAllocations(berth.getId(), now, now.plusHours(1), null).isEmpty())
                .count();
        return new PortResponse(port.getId(), port.getPortId(), port.getPortName(), port.getLocation(), port.getPortCode(), port.getDescription(), total, available);
    }

    private boolean matches(String query, String... values) {
        if (clean(query) == null) return true;
        String term = query.trim().toLowerCase(Locale.ROOT);
        for (String value : values) if (value != null && value.toLowerCase(Locale.ROOT).contains(term)) return true;
        return false;
    }

    private String clean(String value) { return value == null ? null : value.trim(); }
}
