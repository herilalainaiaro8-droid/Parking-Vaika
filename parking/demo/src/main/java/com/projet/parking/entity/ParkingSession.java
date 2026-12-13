package com.projet.parking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represente un cycle d'occupation d'une place : de l'entree du vehicule
 * jusqu'a sa sortie (avec calcul du montant facture).
 */
@Entity
@Table(name = "parking_sessions")
public class ParkingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(optional = false)
    @JoinColumn(name = "space_id", nullable = false)
    private ParkingSpace space;

    @ManyToOne
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @Column(nullable = false)
    private LocalDateTime dateHeureEntree;

    private LocalDateTime dateHeureSortie;

    private Double montant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SessionStatus statut = SessionStatus.EN_COURS;

    public ParkingSession() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public ParkingSpace getSpace() { return space; }
    public void setSpace(ParkingSpace space) { this.space = space; }
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public LocalDateTime getDateHeureEntree() { return dateHeureEntree; }
    public void setDateHeureEntree(LocalDateTime dateHeureEntree) { this.dateHeureEntree = dateHeureEntree; }
    public LocalDateTime getDateHeureSortie() { return dateHeureSortie; }
    public void setDateHeureSortie(LocalDateTime dateHeureSortie) { this.dateHeureSortie = dateHeureSortie; }
    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }
    public SessionStatus getStatut() { return statut; }
    public void setStatut(SessionStatus statut) { this.statut = statut; }
}
