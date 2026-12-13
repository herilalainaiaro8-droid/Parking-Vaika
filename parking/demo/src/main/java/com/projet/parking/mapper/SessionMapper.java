package com.projet.parking.mapper;

import com.projet.parking.dto.response.SessionResponse;
import com.projet.parking.entity.ParkingSession;
import org.springframework.stereotype.Component;

@Component
public class SessionMapper {
    public SessionResponse toResponse(ParkingSession s) {
        SessionResponse r = new SessionResponse();
        r.setId(s.getId());
        r.setVehicleImmatriculation(s.getVehicle().getImmatriculation());
        r.setSpaceNumero(s.getSpace().getNumero());
        r.setReservationId(s.getReservation() != null ? s.getReservation().getId() : null);
        r.setDateHeureEntree(s.getDateHeureEntree());
        r.setDateHeureSortie(s.getDateHeureSortie());
        r.setMontant(s.getMontant());
        r.setStatut(s.getStatut());
        return r;
    }
}
