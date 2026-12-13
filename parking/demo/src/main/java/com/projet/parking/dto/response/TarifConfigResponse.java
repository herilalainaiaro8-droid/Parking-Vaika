package com.projet.parking.dto.response;

public class TarifConfigResponse {
    private Double tarifHoraireBase;
    private Double majorationVipPourcent;
    private Double reductionAbonnePourcent;
    private Double forfaitJournalierMontant;
    private Double majorationDepassementPourcent;

    public TarifConfigResponse() {}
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
