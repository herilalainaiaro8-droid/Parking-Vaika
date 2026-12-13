package com.projet.parking.util;

import com.projet.parking.entity.SubscriptionStatus;
import com.projet.parking.entity.SubscriptionType;

import java.time.LocalDate;

/**
 * Determine automatiquement la date de fin d'un abonnement a partir de son
 * type et de sa date de debut, ainsi que la validite courante de l'abonnement
 * (point 5 du cahier des charges parking : "le systeme devra automatiquement
 * determiner si l'abonnement est valide").
 */
public final class SubscriptionCalculator {

    private SubscriptionCalculator() {}

    public static LocalDate calculerDateFin(LocalDate dateDebut, SubscriptionType type) {
        return switch (type) {
            case JOURNALIER -> dateDebut.plusDays(1);
            case HEBDOMADAIRE -> dateDebut.plusWeeks(1);
            case MENSUEL -> dateDebut.plusMonths(1);
            case ANNUEL -> dateDebut.plusYears(1);
        };
    }

    public static SubscriptionStatus calculerStatut(LocalDate dateDebut, LocalDate dateFin, SubscriptionStatus statutActuel, LocalDate aujourdHui) {
        if (statutActuel == SubscriptionStatus.ANNULE) {
            return SubscriptionStatus.ANNULE;
        }
        if (aujourdHui.isBefore(dateDebut)) {
            return SubscriptionStatus.A_VENIR;
        }
        if (aujourdHui.isAfter(dateFin)) {
            return SubscriptionStatus.EXPIRE;
        }
        return SubscriptionStatus.ACTIF;
    }
}
