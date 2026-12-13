package com.projet.parking.service;

import com.projet.parking.dto.request.VehicleRequest;
import com.projet.parking.dto.response.VehicleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VehicleService {
    VehicleResponse create(VehicleRequest request);
    VehicleResponse update(Long id, VehicleRequest request);
    VehicleResponse getById(Long id);
    Page<VehicleResponse> search(String immatriculation, Pageable pageable);
    void delete(Long id);
}
