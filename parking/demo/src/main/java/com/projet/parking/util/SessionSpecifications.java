package com.projet.parking.util;

import com.projet.parking.entity.ParkingSession;
import com.projet.parking.entity.SessionStatus;
import org.springframework.data.jpa.domain.Specification;

/** Criteres de recherche/filtrage combinables pour GET /api/parking/sessions. */
public final class SessionSpecifications {

    private SessionSpecifications() {}

    public static Specification<ParkingSession> withStatut(SessionStatus statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }

    public static Specification<ParkingSession> withVehicleId(Long vehicleId) {
        return (root, query, cb) -> vehicleId == null ? null : cb.equal(root.get("vehicle").get("id"), vehicleId);
    }
}
