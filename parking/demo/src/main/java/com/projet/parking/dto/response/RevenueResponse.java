package com.projet.parking.dto.response;

public class RevenueResponse {
    private long nombreSessions;
    private double montantTotal;
    private double montantMoyen;

    public RevenueResponse() {}
    public long getNombreSessions() { return nombreSessions; }
    public void setNombreSessions(long nombreSessions) { this.nombreSessions = nombreSessions; }
    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }
    public double getMontantMoyen() { return montantMoyen; }
    public void setMontantMoyen(double montantMoyen) { this.montantMoyen = montantMoyen; }
}
