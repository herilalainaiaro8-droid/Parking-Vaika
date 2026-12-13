package com.projet.parking.controller.rest;

import com.projet.parking.dto.request.CreateSubscriptionRequest;
import com.projet.parking.dto.response.SubscriptionResponse;
import com.projet.parking.entity.SubscriptionStatus;
import com.projet.parking.entity.SubscriptionType;
import com.projet.parking.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionRestController {

    private final SubscriptionService subscriptionService;

    public SubscriptionRestController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SubscriptionResponse> create(@Valid @RequestBody CreateSubscriptionRequest request) {
        return new ResponseEntity<>(this.subscriptionService.create(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<SubscriptionResponse>> search(
            @RequestParam(required = false) SubscriptionStatus statut,
            @RequestParam(required = false) SubscriptionType type,
            @RequestParam(required = false) Long userId,
            Pageable pageable) {
        return ResponseEntity.ok(this.subscriptionService.search(statut, type, userId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(this.subscriptionService.getById(id));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SubscriptionResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(this.subscriptionService.cancel(id));
    }
}
