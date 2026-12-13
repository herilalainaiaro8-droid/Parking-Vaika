package com.projet.parking.dto.request;

import jakarta.validation.constraints.NotNull;

public class ExitRequest {

    @NotNull(message = "L'ID du vehicule est obligatoire")
    private Long vehicleId;

    public ExitRequest() {}
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
}
