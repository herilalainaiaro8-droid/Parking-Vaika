package com.projet.parking.dto.response;

import com.projet.parking.entity.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {
    private Long id;
    private String userNom;
    private String vehicleImmatriculation;
    private String spaceNumero;
    private LocalDateTime dateHeureArriveePrevue;
    private LocalDateTime dateHeureDepartPrevue;
    private ReservationStatus statut;

    public ReservationResponse() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserNom() { return userNom; }
    public void setUserNom(String userNom) { this.userNom = userNom; }
    public String getVehicleImmatriculation() { return vehicleImmatriculation; }
    public void setVehicleImmatriculation(String vehicleImmatriculation) { this.vehicleImmatriculation = vehicleImmatriculation; }
    public String getSpaceNumero() { return spaceNumero; }
    public void setSpaceNumero(String spaceNumero) { this.spaceNumero = spaceNumero; }
    public LocalDateTime getDateHeureArriveePrevue() { return dateHeureArriveePrevue; }
    public void setDateHeureArriveePrevue(LocalDateTime dateHeureArriveePrevue) { this.dateHeureArriveePrevue = dateHeureArriveePrevue; }
    public LocalDateTime getDateHeureDepartPrevue() { return dateHeureDepartPrevue; }
    public void setDateHeureDepartPrevue(LocalDateTime dateHeureDepartPrevue) { this.dateHeureDepartPrevue = dateHeureDepartPrevue; }
    public ReservationStatus getStatut() { return statut; }
    public void setStatut(ReservationStatus statut) { this.statut = statut; }
}
