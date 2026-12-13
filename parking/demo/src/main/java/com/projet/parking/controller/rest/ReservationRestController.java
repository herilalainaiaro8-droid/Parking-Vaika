package com.projet.parking.controller.rest;

import com.projet.parking.dto.request.CreateReservationRequest;
import com.projet.parking.dto.response.ReservationResponse;
import com.projet.parking.entity.ReservationStatus;
import com.projet.parking.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationRestController {

    private final ReservationService reservationService;

    public ReservationRestController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody CreateReservationRequest request) {
        return new ResponseEntity<>(this.reservationService.create(request), HttpStatus.CREATED);
    }

    /** GET /api/reservations?statut=CONFIRMEE&userId=3&page=0&size=10&sort=dateHeureArriveePrevue,asc */
    @GetMapping
    public ResponseEntity<Page<ReservationResponse>> search(
            @RequestParam(required = false) ReservationStatus statut,
            @RequestParam(required = false) Long userId,
            Pageable pageable) {
        return ResponseEntity.ok(this.reservationService.search(statut, userId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(this.reservationService.getById(id));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ReservationResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(this.reservationService.cancel(id));
    }
}
