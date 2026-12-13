package com.projet.parking.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String immatriculation;

    @Column(length = 60)
    private String marque;

    @Column(length = 60)
    private String modele;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VehicleType typeVehicule = VehicleType.VOITURE;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private ParkingUser proprietaire;

    public Vehicle() {}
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
    public ParkingUser getProprietaire() { return proprietaire; }
    public void setProprietaire(ParkingUser proprietaire) { this.proprietaire = proprietaire; }
}
