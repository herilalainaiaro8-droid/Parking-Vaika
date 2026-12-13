package com.projet.parking.dto.response;

import com.projet.parking.entity.UserCategory;

public class UserResponse {
    private Long id;
    private String nom;
    private String email;
    private String telephone;
    private UserCategory categorie;
    private int nombreVehicules;

    public UserResponse() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public UserCategory getCategorie() { return categorie; }
    public void setCategorie(UserCategory categorie) { this.categorie = categorie; }
    public int getNombreVehicules() { return nombreVehicules; }
    public void setNombreVehicules(int nombreVehicules) { this.nombreVehicules = nombreVehicules; }
}
