package com.projet.parking.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CreateReservationRequest {

    @NotNull(message = "L'ID de l'utilisateur est obligatoire")
    private Long userId;

    @NotNull(message = "L'ID du vehicule est obligatoire")
    private Long vehicleId;

    @NotNull(message = "La date/heure d'arrivee prevue est obligatoire")
    @Future(message = "La date d'arrivee doit etre dans le futur")
    private LocalDateTime dateHeureArriveePrevue;

    @NotNull(message = "La date/heure de depart prevue est obligatoire")
    private LocalDateTime dateHeureDepartPrevue;

    public CreateReservationRequest() {}
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public LocalDateTime getDateHeureArriveePrevue() { return dateHeureArriveePrevue; }
    public void setDateHeureArriveePrevue(LocalDateTime dateHeureArriveePrevue) { this.dateHeureArriveePrevue = dateHeureArriveePrevue; }
    public LocalDateTime getDateHeureDepartPrevue() { return dateHeureDepartPrevue; }
    public void setDateHeureDepartPrevue(LocalDateTime dateHeureDepartPrevue) { this.dateHeureDepartPrevue = dateHeureDepartPrevue; }
}
