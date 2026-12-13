package com.projet.parking.controller.rest;

import com.projet.parking.dto.request.SpaceRequest;
import com.projet.parking.dto.response.OccupancyResponse;
import com.projet.parking.dto.response.SpaceResponse;
import com.projet.parking.entity.SpaceStatus;
import com.projet.parking.entity.SpaceType;
import com.projet.parking.service.SpaceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parking/spaces")
public class SpaceRestController {

    private final SpaceService spaceService;

    public SpaceRestController(SpaceService spaceService) {
        this.spaceService = spaceService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SpaceResponse> create(@Valid @RequestBody SpaceRequest request) {
        return new ResponseEntity<>(this.spaceService.create(request), HttpStatus.CREATED);
    }

    /** GET /api/parking/spaces?statut=LIBRE&type=VIP&zone=A&page=0&size=10&sort=numero,asc */
    @GetMapping
    public ResponseEntity<Page<SpaceResponse>> search(
            @RequestParam(required = false) SpaceStatus statut,
            @RequestParam(required = false) SpaceType type,
            @RequestParam(required = false) String zone,
            Pageable pageable) {
        return ResponseEntity.ok(this.spaceService.search(statut, type, zone, pageable));
    }

    /** Toutes les places (sans pagination) : plan du parking. */
    @GetMapping("/all")
    public ResponseEntity<List<SpaceResponse>> listAll() {
        return ResponseEntity.ok(this.spaceService.listAll());
    }

    @GetMapping("/available")
    public ResponseEntity<List<SpaceResponse>> available(@RequestParam(required = false) SpaceType type) {
        return ResponseEntity.ok(this.spaceService.available(type));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SpaceResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(this.spaceService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SpaceResponse> update(@PathVariable Long id, @Valid @RequestBody SpaceRequest request) {
        return ResponseEntity.ok(this.spaceService.update(id, request));
    }

    @PostMapping("/{id}/hors-service")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> setHorsService(@PathVariable Long id, @RequestParam(defaultValue = "true") boolean value) {
        this.spaceService.setHorsService(id, value);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        this.spaceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
