package com.projet.parking.service;

import com.projet.parking.dto.request.EntryRequest;
import com.projet.parking.dto.request.ExitRequest;
import com.projet.parking.dto.response.RevenueResponse;
import com.projet.parking.dto.response.SessionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

public interface ParkingSessionService {
    SessionResponse enter(EntryRequest request);
    SessionResponse exit(ExitRequest request);
    SessionResponse getById(Long id);
    Page<SessionResponse> search(Pageable pageable);
    RevenueResponse revenue(LocalDate from, LocalDate to);

    /** Sessions facturees (terminees) sur une periode — alimente la page Facturation. */
    Page<SessionResponse> searchBilling(LocalDate from, LocalDate to, Pageable pageable);

    /** Vehicules actuellement stationnes (sessions EN_COURS). */
    Page<SessionResponse> searchActive(Pageable pageable);
}
