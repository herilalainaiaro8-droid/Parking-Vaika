package com.projet.parking.dto.request;

import com.projet.parking.entity.SpaceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SpaceRequest {

    @NotBlank(message = "Le numero de place est obligatoire")
    private String numero;

    @NotBlank(message = "La zone est obligatoire")
    private String zone;

    @NotNull(message = "Le type de place est obligatoire")
    private SpaceType type;

    public SpaceRequest() {}
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public SpaceType getType() { return type; }
    public void setType(SpaceType type) { this.type = type; }
}
