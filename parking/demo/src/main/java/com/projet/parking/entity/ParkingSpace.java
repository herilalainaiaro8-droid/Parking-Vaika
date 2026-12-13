package com.projet.parking.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "parking_spaces")
public class ParkingSpace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false, length = 30)
    private String zone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SpaceType type = SpaceType.STANDARD;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SpaceStatus statut = SpaceStatus.LIBRE;

    public ParkingSpace() {}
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
