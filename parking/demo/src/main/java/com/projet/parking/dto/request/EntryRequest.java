package com.projet.parking.dto.request;

import jakarta.validation.constraints.NotNull;

public class EntryRequest {

    @NotNull(message = "L'ID du vehicule est obligatoire")
    private Long vehicleId;

    /** Optionnel : si le vehicule a une reservation en cours, on la rattache. */
    private Long reservationId;

    public EntryRequest() {}
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
}
