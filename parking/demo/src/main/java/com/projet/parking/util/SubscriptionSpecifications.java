package com.projet.parking.util;

import com.projet.parking.entity.Subscription;
import com.projet.parking.entity.SubscriptionStatus;
import com.projet.parking.entity.SubscriptionType;
import org.springframework.data.jpa.domain.Specification;

/** Criteres de recherche/filtrage combinables pour GET /api/subscriptions. */
public final class SubscriptionSpecifications {

    private SubscriptionSpecifications() {}

    public static Specification<Subscription> withStatut(SubscriptionStatus statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }

    public static Specification<Subscription> withType(SubscriptionType type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<Subscription> withUserId(Long userId) {
        return (root, query, cb) -> userId == null ? null : cb.equal(root.get("user").get("id"), userId);
    }
}
