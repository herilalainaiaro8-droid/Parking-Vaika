package com.projet.parking.controller.rest;

import com.projet.parking.dto.request.TarifConfigRequest;
import com.projet.parking.dto.response.TarifConfigResponse;
import com.projet.parking.service.TarifConfigService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parking/config")
public class TarifConfigRestController {

    private final TarifConfigService tarifConfigService;

    public TarifConfigRestController(TarifConfigService tarifConfigService) {
        this.tarifConfigService = tarifConfigService;
    }

    @GetMapping
    public ResponseEntity<TarifConfigResponse> get() {
        return ResponseEntity.ok(this.tarifConfigService.get());
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TarifConfigResponse> update(@Valid @RequestBody TarifConfigRequest request) {
        return ResponseEntity.ok(this.tarifConfigService.update(request));
    }
}
