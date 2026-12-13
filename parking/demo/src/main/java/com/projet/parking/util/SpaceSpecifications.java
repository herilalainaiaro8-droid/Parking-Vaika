package com.projet.parking.util;

import com.projet.parking.entity.ParkingSpace;
import com.projet.parking.entity.SpaceStatus;
import com.projet.parking.entity.SpaceType;
import org.springframework.data.jpa.domain.Specification;

/** Criteres de recherche/filtrage combinables pour GET /api/parking/spaces. */
public final class SpaceSpecifications {

    private SpaceSpecifications() {}

    public static Specification<ParkingSpace> withStatut(SpaceStatus statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }

    public static Specification<ParkingSpace> withType(SpaceType type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<ParkingSpace> withZone(String zone) {
        return (root, query, cb) -> (zone == null || zone.isBlank()) ? null : cb.equal(cb.lower(root.get("zone")), zone.toLowerCase());
    }
}
