package com.projet.parking.service;

import com.projet.parking.dto.request.CreateReservationRequest;
import com.projet.parking.dto.response.ReservationResponse;
import com.projet.parking.entity.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReservationService {
    ReservationResponse create(CreateReservationRequest request);
    ReservationResponse getById(Long id);
    Page<ReservationResponse> search(ReservationStatus statut, Long userId, Pageable pageable);
    ReservationResponse cancel(Long id);
}
