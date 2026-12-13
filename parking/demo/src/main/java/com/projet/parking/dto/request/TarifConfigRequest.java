package com.projet.parking.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class TarifConfigRequest {

    @NotNull @Positive(message = "Le tarif horaire de base doit etre positif")
    private Double tarifHoraireBase;

    @NotNull @PositiveOrZero(message = "La majoration VIP ne peut pas etre negative")
    private Double majorationVipPourcent;

    @NotNull @PositiveOrZero(message = "La reduction abonne ne peut pas etre negative")
    private Double reductionAbonnePourcent;

    @NotNull @Positive(message = "Le forfait journalier doit etre positif")
    private Double forfaitJournalierMontant;

    @NotNull @PositiveOrZero(message = "La majoration de depassement ne peut pas etre negative")
    private Double majorationDepassementPourcent;

    public TarifConfigRequest() {}
    public Double getTarifHoraireBase() { return tarifHoraireBase; }
    public void setTarifHoraireBase(Double tarifHoraireBase) { this.tarifHoraireBase = tarifHoraireBase; }
    public Double getMajorationVipPourcent() { return majorationVipPourcent; }
    public void setMajorationVipPourcent(Double majorationVipPourcent) { this.majorationVipPourcent = majorationVipPourcent; }
    public Double getReductionAbonnePourcent() { return reductionAbonnePourcent; }
    public void setReductionAbonnePourcent(Double reductionAbonnePourcent) { this.reductionAbonnePourcent = reductionAbonnePourcent; }
    public Double getForfaitJournalierMontant() { return forfaitJournalierMontant; }
    public void setForfaitJournalierMontant(Double forfaitJournalierMontant) { this.forfaitJournalierMontant = forfaitJournalierMontant; }
    public Double getMajorationDepassementPourcent() { return majorationDepassementPourcent; }
    public void setMajorationDepassementPourcent(Double majorationDepassementPourcent) { this.majorationDepassementPourcent = majorationDepassementPourcent; }
}
