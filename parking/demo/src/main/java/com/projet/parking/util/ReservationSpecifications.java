package com.projet.parking.util;

import com.projet.parking.entity.Reservation;
import com.projet.parking.entity.ReservationStatus;
import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDate;

/** Criteres de recherche/filtrage combinables pour GET /api/reservations. */
public final class ReservationSpecifications {

    private ReservationSpecifications() {}

    public static Specification<Reservation> withStatut(ReservationStatus statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }

    public static Specification<Reservation> withUserId(Long userId) {
        return (root, query, cb) -> userId == null ? null : cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<Reservation> withSpaceId(Long spaceId) {
        return (root, query, cb) -> spaceId == null ? null : cb.equal(root.get("space").get("id"), spaceId);
    }

    public static Specification<Reservation> arrivingOn(LocalDate date) {
        return (root, query, cb) -> date == null ? null
                : cb.between(root.get("dateHeureArriveePrevue"), date.atStartOfDay(), date.atTime(23, 59, 59));
    }
}
