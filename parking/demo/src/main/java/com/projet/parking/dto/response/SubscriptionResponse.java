package com.projet.parking.dto.response;

import com.projet.parking.entity.SubscriptionStatus;
import com.projet.parking.entity.SubscriptionType;
import java.time.LocalDate;

public class SubscriptionResponse {
    private Long id;
    private String userNom;
    private String vehicleImmatriculation;
    private SubscriptionType type;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private SubscriptionStatus statut;

    public SubscriptionResponse() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserNom() { return userNom; }
    public void setUserNom(String userNom) { this.userNom = userNom; }
    public String getVehicleImmatriculation() { return vehicleImmatriculation; }
    public void setVehicleImmatriculation(String vehicleImmatriculation) { this.vehicleImmatriculation = vehicleImmatriculation; }
    public SubscriptionType getType() { return type; }
    public void setType(SubscriptionType type) { this.type = type; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public SubscriptionStatus getStatut() { return statut; }
    public void setStatut(SubscriptionStatus statut) { this.statut = statut; }
}
