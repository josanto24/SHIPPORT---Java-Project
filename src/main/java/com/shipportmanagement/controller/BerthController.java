package com.shipportmanagement.controller;

import com.shipportmanagement.dto.OperationalDtos.BerthRequest;
import com.shipportmanagement.dto.OperationalDtos.BerthResponse;
import com.shipportmanagement.service.BerthService;
import com.shipportmanagement.service.OperationalAuthorizationService;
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
@RequestMapping("/api/berths")
public class BerthController {
    private final BerthService berths;
    private final OperationalAuthorizationService authorization;

    public BerthController(BerthService berths, OperationalAuthorizationService authorization) {
        this.berths = berths;
        this.authorization = authorization;
    }

    @GetMapping
    public List<BerthResponse> list(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) Long portId,
                                    HttpServletRequest request) {
        authorization.requireReadAccess(request);
        return berths.list(q, portId);
    }

    @GetMapping("/{id}")
    public BerthResponse get(@PathVariable Long id, HttpServletRequest request) {
        authorization.requireReadAccess(request);
        return berths.get(id);
    }

    @PostMapping
    public ResponseEntity<BerthResponse> create(@RequestBody BerthRequest body, HttpServletRequest request) {
        authorization.requireAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(berths.create(body));
    }

    @PutMapping("/{id}")
    public BerthResponse update(@PathVariable Long id, @RequestBody BerthRequest body, HttpServletRequest request) {
        authorization.requireAdmin(request);
        return berths.update(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        authorization.requireAdmin(request);
        berths.delete(id);
        return ResponseEntity.noContent().build();
    }
}
