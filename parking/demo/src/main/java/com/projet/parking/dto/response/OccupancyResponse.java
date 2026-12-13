package com.projet.parking.dto.response;

import java.util.Map;

public class OccupancyResponse {
    private long totalPlaces;
    private long placesLibres;
    private long placesOccupees;
    private long placesReservees;
    private long placesHorsService;
    private double tauxOccupationPourcent;
    private Map<String, Long> parType;
    private Map<String, Long> parZone;

    public OccupancyResponse() {}
    public long getTotalPlaces() { return totalPlaces; }
    public void setTotalPlaces(long totalPlaces) { this.totalPlaces = totalPlaces; }
    public long getPlacesLibres() { return placesLibres; }
    public void setPlacesLibres(long placesLibres) { this.placesLibres = placesLibres; }
    public long getPlacesOccupees() { return placesOccupees; }
    public void setPlacesOccupees(long placesOccupees) { this.placesOccupees = placesOccupees; }
    public long getPlacesReservees() { return placesReservees; }
    public void setPlacesReservees(long placesReservees) { this.placesReservees = placesReservees; }
    public long getPlacesHorsService() { return placesHorsService; }
    public void setPlacesHorsService(long placesHorsService) { this.placesHorsService = placesHorsService; }
    public double getTauxOccupationPourcent() { return tauxOccupationPourcent; }
    public void setTauxOccupationPourcent(double tauxOccupationPourcent) { this.tauxOccupationPourcent = tauxOccupationPourcent; }
    public Map<String, Long> getParType() { return parType; }
    public void setParType(Map<String, Long> parType) { this.parType = parType; }
    public Map<String, Long> getParZone() { return parZone; }
    public void setParZone(Map<String, Long> parZone) { this.parZone = parZone; }
}
