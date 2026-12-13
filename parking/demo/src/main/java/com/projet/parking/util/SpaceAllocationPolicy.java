package com.projet.parking.util;

import com.projet.parking.entity.SpaceType;
import com.projet.parking.entity.UserCategory;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Regles de priorite pour l'attribution automatique d'une place (point 7 du
 * cahier des charges) : un utilisateur PMR est cherche en priorite sur une
 * place PMR, un abonne actif sur une place ABONNE, un VIP sur une place VIP —
 * puis, si aucune place du type prefere n'est libre, on retombe sur les
 * types suivants (regle de substitution), en reservant les places PMR aux
 * profils non-PMR uniquement en tout dernier recours.
 */
public final class SpaceAllocationPolicy {

    private SpaceAllocationPolicy() {}

    public static List<SpaceType> preferredTypes(UserCategory categorie, boolean abonnementActif) {
        Set<SpaceType> order = new LinkedHashSet<>();
        if (categorie == UserCategory.PMR) {
            order.add(SpaceType.PMR);
        }
        if (abonnementActif) {
            order.add(SpaceType.ABONNE);
        }
        if (categorie == UserCategory.VIP) {
            order.add(SpaceType.VIP);
        }
        order.add(SpaceType.STANDARD);
        order.add(SpaceType.VIP);
        order.add(SpaceType.ABONNE);
        if (categorie != UserCategory.PMR) {
            order.add(SpaceType.PMR);
        }
        return List.copyOf(order);
    }
}
