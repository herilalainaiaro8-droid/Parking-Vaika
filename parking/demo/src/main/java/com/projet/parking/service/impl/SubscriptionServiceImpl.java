package com.projet.parking.service.impl;

import com.projet.parking.dto.request.CreateSubscriptionRequest;
import com.projet.parking.dto.response.SubscriptionResponse;
import com.projet.parking.entity.*;
import com.projet.parking.exception.InvalidOperationException;
import com.projet.parking.exception.ResourceNotFoundException;
import com.projet.parking.mapper.SubscriptionMapper;
import com.projet.parking.repository.ParkingUserRepository;
import com.projet.parking.repository.SubscriptionRepository;
import com.projet.parking.repository.VehicleRepository;
import com.projet.parking.service.SubscriptionService;
import com.projet.parking.util.SubscriptionCalculator;
import com.projet.parking.util.SubscriptionSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final ParkingUserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final SubscriptionMapper mapper;

    public SubscriptionServiceImpl(SubscriptionRepository subscriptionRepository, ParkingUserRepository userRepository,
                                    VehicleRepository vehicleRepository, SubscriptionMapper mapper) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.mapper = mapper;
    }

    @Override
    public SubscriptionResponse create(CreateSubscriptionRequest request) {
        ParkingUser user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + request.getUserId()));
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + request.getVehicleId()));

        LocalDate dateFin = SubscriptionCalculator.calculerDateFin(request.getDateDebut(), request.getType());

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setVehicle(vehicle);
        subscription.setType(request.getType());
        subscription.setDateDebut(request.getDateDebut());
        subscription.setDateFin(dateFin);
        subscription.setStatut(SubscriptionCalculator.calculerStatut(
                request.getDateDebut(), dateFin, SubscriptionStatus.A_VENIR, LocalDate.now()));

        Subscription saved = subscriptionRepository.save(subscription);
        return mapper.toResponse(refreshStatus(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionResponse getById(Long id) {
        return mapper.toResponse(refreshStatus(findOrThrow(id)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SubscriptionResponse> search(SubscriptionStatus statut, SubscriptionType type, Long userId, Pageable pageable) {
        Specification<Subscription> spec = Specification.allOf(
                SubscriptionSpecifications.withType(type),
                SubscriptionSpecifications.withUserId(userId));

        if (statut == null) {
            return subscriptionRepository.findAll(spec, pageable).map(s -> mapper.toResponse(refreshStatus(s)));
        }

        // Le statut effectif (A_VENIR / ACTIF / EXPIRE) est recalcule a la volee et peut
        // differer de la valeur en base tant que l'abonnement n'a pas ete relu depuis :
        // on filtre donc en memoire une fois les statuts rafraichis.
        java.util.List<SubscriptionResponse> filtered = subscriptionRepository.findAll(spec).stream()
                .map(this::refreshStatus)
                .map(mapper::toResponse)
                .filter(r -> r.getStatut() == statut)
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        java.util.List<SubscriptionResponse> pageContent = start >= filtered.size()
                ? java.util.List.of()
                : filtered.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, filtered.size());
    }

    @Override
    public SubscriptionResponse cancel(Long id) {
        Subscription subscription = findOrThrow(id);
        if (subscription.getStatut() == SubscriptionStatus.ANNULE) {
            throw new InvalidOperationException("Cet abonnement est deja annule");
        }
        subscription.setStatut(SubscriptionStatus.ANNULE);
        return mapper.toResponse(subscriptionRepository.save(subscription));
    }

    /** Recalcule et persiste le statut courant (A_VENIR / ACTIF / EXPIRE) d'un abonnement. */
    private Subscription refreshStatus(Subscription s) {
        SubscriptionStatus computed = SubscriptionCalculator.calculerStatut(
                s.getDateDebut(), s.getDateFin(), s.getStatut(), LocalDate.now());
        if (computed != s.getStatut()) {
            s.setStatut(computed);
            subscriptionRepository.save(s);
        }
        return s;
    }

    private Subscription findOrThrow(Long id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Abonnement introuvable : " + id));
    }
}
