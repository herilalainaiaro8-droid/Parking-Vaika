package com.projet.parking.dto.request;

import com.projet.parking.entity.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class VehicleRequest {

    @NotBlank(message = "L'immatriculation est obligatoire")
    private String immatriculation;

    private String marque;
    private String modele;

    @NotNull(message = "Le type de vehicule est obligatoire")
    private VehicleType typeVehicule;

    @NotNull(message = "Le proprietaire (userId) est obligatoire")
    private Long userId;

    public VehicleRequest() {}
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public VehicleType getTypeVehicule() { return typeVehicule; }
    public void setTypeVehicule(VehicleType typeVehicule) { this.typeVehicule = typeVehicule; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
