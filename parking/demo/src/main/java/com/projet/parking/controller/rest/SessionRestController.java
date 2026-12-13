package com.projet.parking.controller.rest;

import com.projet.parking.dto.request.EntryRequest;
import com.projet.parking.dto.request.ExitRequest;
import com.projet.parking.dto.response.RevenueResponse;
import com.projet.parking.dto.response.SessionResponse;
import com.projet.parking.service.ParkingSessionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/parking")
public class SessionRestController {

    private final ParkingSessionService sessionService;

    public SessionRestController(ParkingSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/entries")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    public ResponseEntity<SessionResponse> enter(@Valid @RequestBody EntryRequest request) {
        return new ResponseEntity<>(this.sessionService.enter(request), HttpStatus.CREATED);
    }

    @PostMapping("/exits")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    public ResponseEntity<SessionResponse> exit(@Valid @RequestBody ExitRequest request) {
        return ResponseEntity.ok(this.sessionService.exit(request));
    }

    @GetMapping("/sessions")
    public ResponseEntity<Page<SessionResponse>> search(Pageable pageable) {
        return ResponseEntity.ok(this.sessionService.search(pageable));
    }

    /** Vehicules actuellement stationnes (sessions EN_COURS). */
    @GetMapping("/sessions/active")
    public ResponseEntity<Page<SessionResponse>> active(Pageable pageable) {
        return ResponseEntity.ok(this.sessionService.searchActive(pageable));
    }

    /** Sessions facturees sur une periode (page Facturation). */
    @GetMapping("/billing")
    public ResponseEntity<Page<SessionResponse>> billing(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Pageable pageable) {
        return ResponseEntity.ok(this.sessionService.searchBilling(from, to, pageable));
    }

    @GetMapping("/sessions/{id}")
    public ResponseEntity<SessionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(this.sessionService.getById(id));
    }

    @GetMapping("/revenue")
    public ResponseEntity<RevenueResponse> revenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(this.sessionService.revenue(from, to));
    }
}
