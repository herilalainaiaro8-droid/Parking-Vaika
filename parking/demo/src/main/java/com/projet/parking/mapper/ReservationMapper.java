package com.projet.parking.mapper;

import com.projet.parking.dto.response.ReservationResponse;
import com.projet.parking.entity.Reservation;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {
    public ReservationResponse toResponse(Reservation res) {
        ReservationResponse r = new ReservationResponse();
        r.setId(res.getId());
        r.setUserNom(res.getUser().getNom());
        r.setVehicleImmatriculation(res.getVehicle().getImmatriculation());
        r.setSpaceNumero(res.getSpace().getNumero());
        r.setDateHeureArriveePrevue(res.getDateHeureArriveePrevue());
        r.setDateHeureDepartPrevue(res.getDateHeureDepartPrevue());
        r.setStatut(res.getStatut());
        return r;
    }
}
