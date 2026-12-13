package com.projet.parking.mapper;

import com.projet.parking.dto.response.VehicleResponse;
import com.projet.parking.entity.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapper {
    public VehicleResponse toResponse(Vehicle v) {
        VehicleResponse r = new VehicleResponse();
        r.setId(v.getId());
        r.setImmatriculation(v.getImmatriculation());
        r.setMarque(v.getMarque());
        r.setModele(v.getModele());
        r.setTypeVehicule(v.getTypeVehicule());
        r.setUserId(v.getProprietaire().getId());
        r.setUserNom(v.getProprietaire().getNom());
        return r;
    }
}
