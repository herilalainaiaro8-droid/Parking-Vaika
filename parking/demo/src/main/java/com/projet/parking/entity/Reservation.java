package com.projet.parking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private ParkingUser user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(optional = false)
    @JoinColumn(name = "space_id", nullable = false)
    private ParkingSpace space;

    @Column(nullable = false)
    private LocalDateTime dateHeureArriveePrevue;

    @Column(nullable = false)
    private LocalDateTime dateHeureDepartPrevue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus statut = ReservationStatus.CONFIRMEE;

    public Reservation() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ParkingUser getUser() { return user; }
    public void setUser(ParkingUser user) { this.user = user; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public ParkingSpace getSpace() { return space; }
    public void setSpace(ParkingSpace space) { this.space = space; }
    public LocalDateTime getDateHeureArriveePrevue() { return dateHeureArriveePrevue; }
    public void setDateHeureArriveePrevue(LocalDateTime dateHeureArriveePrevue) { this.dateHeureArriveePrevue = dateHeureArriveePrevue; }
    public LocalDateTime getDateHeureDepartPrevue() { return dateHeureDepartPrevue; }
    public void setDateHeureDepartPrevue(LocalDateTime dateHeureDepartPrevue) { this.dateHeureDepartPrevue = dateHeureDepartPrevue; }
    public ReservationStatus getStatut() { return statut; }
    public void setStatut(ReservationStatus statut) { this.statut = statut; }
}
