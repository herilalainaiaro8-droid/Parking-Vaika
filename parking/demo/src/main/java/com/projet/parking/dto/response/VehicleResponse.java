package com.projet.parking.dto.response;

import com.projet.parking.entity.VehicleType;

public class VehicleResponse {
    private Long id;
    private String immatriculation;
    private String marque;
    private String modele;
    private VehicleType typeVehicule;
    private Long userId;
    private String userNom;

    public VehicleResponse() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public String getUserNom() { return userNom; }
    public void setUserNom(String userNom) { this.userNom = userNom; }
}
