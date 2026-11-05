package com.shipportmanagement.controller;

import com.shipportmanagement.dto.OperationalDtos.PortRequest;
import com.shipportmanagement.dto.OperationalDtos.PortResponse;
import com.shipportmanagement.service.OperationalAuthorizationService;
import com.shipportmanagement.service.PortService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ports")
public class PortController {
    private final PortService ports;
    private final OperationalAuthorizationService authorization;

    public PortController(PortService ports, OperationalAuthorizationService authorization) {
        this.ports = ports;
        this.authorization = authorization;
    }

    @GetMapping
    public List<PortResponse> list(@RequestParam(required = false) String q, HttpServletRequest request) {
        authorization.requireReadAccess(request);
        return ports.list(q);
    }

    @GetMapping("/{id}")
    public PortResponse get(@PathVariable Long id, HttpServletRequest request) {
        authorization.requireReadAccess(request);
        return ports.get(id);
    }

    @PostMapping
    public ResponseEntity<PortResponse> create(@RequestBody PortRequest body, HttpServletRequest request) {
        authorization.requireAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ports.create(body));
    }

    @PutMapping("/{id}")
    public PortResponse update(@PathVariable Long id, @RequestBody PortRequest body, HttpServletRequest request) {
        authorization.requireAdmin(request);
        return ports.update(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        authorization.requireAdmin(request);
        ports.delete(id);
        return ResponseEntity.noContent().build();
    }
}
