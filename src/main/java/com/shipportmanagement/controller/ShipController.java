package com.shipportmanagement.controller;

import com.shipportmanagement.dto.OperationalDtos.ShipRequest;
import com.shipportmanagement.dto.OperationalDtos.ShipResponse;
import com.shipportmanagement.service.OperationalAuthorizationService;
import com.shipportmanagement.service.ShipService;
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
@RequestMapping("/api/ships")
public class ShipController {
    private final ShipService ships;
    private final OperationalAuthorizationService authorization;

    public ShipController(ShipService ships, OperationalAuthorizationService authorization) {
        this.ships = ships;
        this.authorization = authorization;
    }

    @GetMapping
    public List<ShipResponse> list(@RequestParam(required = false) String q, HttpServletRequest request) {
        authorization.requireReadAccess(request);
        return ships.list(q);
    }

    @GetMapping("/{id}")
    public ShipResponse get(@PathVariable Long id, HttpServletRequest request) {
        authorization.requireReadAccess(request);
        return ships.get(id);
    }

    @PostMapping
    public ResponseEntity<ShipResponse> create(@RequestBody ShipRequest body, HttpServletRequest request) {
        authorization.requireAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ships.create(body));
    }

    @PutMapping("/{id}")
    public ShipResponse update(@PathVariable Long id, @RequestBody ShipRequest body, HttpServletRequest request) {
        authorization.requireAdmin(request);
        return ships.update(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        authorization.requireAdmin(request);
        ships.delete(id);
        return ResponseEntity.noContent().build();
    }
}
