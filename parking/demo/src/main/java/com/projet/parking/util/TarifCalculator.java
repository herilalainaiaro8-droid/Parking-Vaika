package com.projet.parking.util;

import com.projet.parking.entity.TarifConfig;

import java.time.Duration;
import java.time.LocalDateTime;

public final class TarifCalculator {

    private TarifCalculator() {}

    public static double calculer(TarifConfig cfg,
                                   LocalDateTime entree,
                                   LocalDateTime sortie,
                                   LocalDateTime departPrevu,
                                   boolean placeVip,
                                   boolean abonnementActif) {

        long dureeReelleHeures = heuresArrondies(entree, sortie);

        double tarifAjuste = cfg.getTarifHoraireBase();
        if (placeVip) {
            tarifAjuste *= (1 + cfg.getMajorationVipPourcent() / 100.0);
        }
        if (abonnementActif) {
            tarifAjuste *= (1 - cfg.getReductionAbonnePourcent() / 100.0);
        }

        long heuresNormales = dureeReelleHeures;
        long heuresDepassement = 0;

        if (departPrevu != null && sortie.isAfter(departPrevu)) {
            long dureePrevueHeures = heuresArrondies(entree, departPrevu);
            heuresNormales = Math.min(dureeReelleHeures, dureePrevueHeures);
            heuresDepassement = dureeReelleHeures - heuresNormales;
        }

        double montant = heuresNormales * tarifAjuste
                + heuresDepassement * tarifAjuste * (1 + cfg.getMajorationDepassementPourcent() / 100.0);

        if (dureeReelleHeures >= 24 && montant > cfg.getForfaitJournalierMontant()) {
            long jours = (long) Math.ceil(dureeReelleHeures / 24.0);
            double plafond = jours * cfg.getForfaitJournalierMontant();
            montant = Math.min(montant, plafond);
        }

        return Math.round(montant * 100.0) / 100.0;
    }

    private static long heuresArrondies(LocalDateTime debut, LocalDateTime fin) {
        long minutes = Duration.between(debut, fin).toMinutes();
        if (minutes <= 0) return 1;
        return (long) Math.ceil(minutes / 60.0);
    }
}
