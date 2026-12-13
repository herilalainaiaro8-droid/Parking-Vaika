package com.projet.parking.dto.request;

import com.projet.parking.entity.SubscriptionType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class CreateSubscriptionRequest {

    @NotNull(message = "L'ID de l'utilisateur est obligatoire")
    private Long userId;

    @NotNull(message = "L'ID du vehicule est obligatoire")
    private Long vehicleId;

    @NotNull(message = "Le type d'abonnement est obligatoire")
    private SubscriptionType type;

    @NotNull(message = "La date de debut est obligatoire")
    private LocalDate dateDebut;

    public CreateSubscriptionRequest() {}
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public SubscriptionType getType() { return type; }
    public void setType(SubscriptionType type) { this.type = type; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
}
