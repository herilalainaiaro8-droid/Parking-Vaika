package com.projet.parking.service;

import com.projet.parking.dto.request.CreateSubscriptionRequest;
import com.projet.parking.dto.response.SubscriptionResponse;
import com.projet.parking.entity.SubscriptionStatus;
import com.projet.parking.entity.SubscriptionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SubscriptionService {
    SubscriptionResponse create(CreateSubscriptionRequest request);
    SubscriptionResponse getById(Long id);
    Page<SubscriptionResponse> search(SubscriptionStatus statut, SubscriptionType type, Long userId, Pageable pageable);
    SubscriptionResponse cancel(Long id);
}
