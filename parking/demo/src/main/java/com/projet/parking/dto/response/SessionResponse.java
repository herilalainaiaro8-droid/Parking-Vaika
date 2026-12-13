package com.projet.parking.dto.response;

import com.projet.parking.entity.SessionStatus;
import java.time.LocalDateTime;

public class SessionResponse {
    private Long id;
    private String vehicleImmatriculation;
    private String spaceNumero;
    private Long reservationId;
    private LocalDateTime dateHeureEntree;
    private LocalDateTime dateHeureSortie;
    private Double montant;
    private SessionStatus statut;

    public SessionResponse() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getVehicleImmatriculation() { return vehicleImmatriculation; }
    public void setVehicleImmatriculation(String vehicleImmatriculation) { this.vehicleImmatriculation = vehicleImmatriculation; }
    public String getSpaceNumero() { return spaceNumero; }
    public void setSpaceNumero(String spaceNumero) { this.spaceNumero = spaceNumero; }
    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public LocalDateTime getDateHeureEntree() { return dateHeureEntree; }
    public void setDateHeureEntree(LocalDateTime dateHeureEntree) { this.dateHeureEntree = dateHeureEntree; }
    public LocalDateTime getDateHeureSortie() { return dateHeureSortie; }
    public void setDateHeureSortie(LocalDateTime dateHeureSortie) { this.dateHeureSortie = dateHeureSortie; }
    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }
    public SessionStatus getStatut() { return statut; }
    public void setStatut(SessionStatus statut) { this.statut = statut; }
}
