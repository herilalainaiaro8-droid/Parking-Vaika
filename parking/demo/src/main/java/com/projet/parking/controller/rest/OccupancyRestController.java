package com.projet.parking.controller.rest;

import com.projet.parking.dto.response.OccupancyResponse;
import com.projet.parking.service.SpaceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parking")
public class OccupancyRestController {

    private final SpaceService spaceService;

    public OccupancyRestController(SpaceService spaceService) {
        this.spaceService = spaceService;
    }

    @GetMapping("/occupancy")
    public ResponseEntity<OccupancyResponse> occupancy() {
        return ResponseEntity.ok(this.spaceService.occupancy());
    }
}
