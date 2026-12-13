package com.projet.parking.mapper;

import com.projet.parking.dto.response.SubscriptionResponse;
import com.projet.parking.entity.Subscription;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionMapper {
    public SubscriptionResponse toResponse(Subscription s) {
        SubscriptionResponse r = new SubscriptionResponse();
        r.setId(s.getId());
        r.setUserNom(s.getUser().getNom());
        r.setVehicleImmatriculation(s.getVehicle().getImmatriculation());
        r.setType(s.getType());
        r.setDateDebut(s.getDateDebut());
        r.setDateFin(s.getDateFin());
        r.setStatut(s.getStatut());
        return r;
    }
}
