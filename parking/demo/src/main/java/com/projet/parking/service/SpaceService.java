package com.projet.parking.service;

import com.projet.parking.dto.request.SpaceRequest;
import com.projet.parking.dto.response.OccupancyResponse;
import com.projet.parking.dto.response.SpaceResponse;
import com.projet.parking.entity.SpaceStatus;
import com.projet.parking.entity.SpaceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface SpaceService {
    SpaceResponse create(SpaceRequest request);
    SpaceResponse update(Long id, SpaceRequest request);
    SpaceResponse getById(Long id);
    Page<SpaceResponse> search(SpaceStatus statut, SpaceType type, String zone, Pageable pageable);
    List<SpaceResponse> listAll();
    List<SpaceResponse> available(SpaceType type);
    void delete(Long id);
    void setHorsService(Long id, boolean horsService);
    OccupancyResponse occupancy();
}
