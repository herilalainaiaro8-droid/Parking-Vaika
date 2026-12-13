package com.projet.parking.mapper;

import com.projet.parking.dto.response.SpaceResponse;
import com.projet.parking.entity.ParkingSpace;
import org.springframework.stereotype.Component;

@Component
public class SpaceMapper {
    public SpaceResponse toResponse(ParkingSpace s) {
        SpaceResponse r = new SpaceResponse();
        r.setId(s.getId());
        r.setNumero(s.getNumero());
        r.setZone(s.getZone());
        r.setType(s.getType());
        r.setStatut(s.getStatut());
        return r;
    }
}
