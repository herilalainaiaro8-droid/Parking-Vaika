package com.projet.parking.entity;

import jakarta.persistence.*;


@Entity
@Table(name = "tarif_config")
public class TarifConfig {

    @Id
    private Long id = 1L;

    @Column(nullable = false)
    private Double tarifHoraireBase = 2000.0;

    @Column(nullable = false)
    private Double majorationVipPourcent = 50.0;

    @Column(nullable = false)
    private Double reductionAbonnePourcent = 30.0;

    @Column(nullable = false)
    private Double forfaitJournalierMontant = 15000.0;

    @Column(nullable = false)
    private Double majorationDepassementPourcent = 25.0;

    public TarifConfig() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
