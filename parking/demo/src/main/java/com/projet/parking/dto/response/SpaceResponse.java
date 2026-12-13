package com.projet.parking.dto.response;

import com.projet.parking.entity.SpaceStatus;
import com.projet.parking.entity.SpaceType;

public class SpaceResponse {
    private Long id;
    private String numero;
    private String zone;
    private SpaceType type;
    private SpaceStatus statut;

    public SpaceResponse() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public SpaceType getType() { return type; }
    public void setType(SpaceType type) { this.type = type; }
    public SpaceStatus getStatut() { return statut; }
    public void setStatut(SpaceStatus statut) { this.statut = statut; }
}
