package com.projet.parking.service.impl;

import com.projet.parking.dto.request.CreateReservationRequest;
import com.projet.parking.dto.response.ReservationResponse;
import com.projet.parking.entity.*;
import com.projet.parking.exception.BusinessException;
import com.projet.parking.exception.ConflictException;
import com.projet.parking.exception.InvalidOperationException;
import com.projet.parking.exception.ResourceNotFoundException;
import com.projet.parking.mapper.ReservationMapper;
import com.projet.parking.repository.*;
import com.projet.parking.service.ReservationService;
import com.projet.parking.util.ReservationSpecifications;
import com.projet.parking.util.SpaceAllocationPolicy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ParkingUserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSpaceRepository spaceRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ReservationMapper mapper;

    public ReservationServiceImpl(ReservationRepository reservationRepository, ParkingUserRepository userRepository,
                                   VehicleRepository vehicleRepository, ParkingSpaceRepository spaceRepository,
                                   SubscriptionRepository subscriptionRepository, ReservationMapper mapper) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.spaceRepository = spaceRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.mapper = mapper;
    }

    /**
     * Operation critique transactionnelle (point 7 du cahier des charges) :
     * verifier la disponibilite, attribuer automatiquement une place
     * compatible, creer la reservation et faire passer la place en
     * RESERVEE — le tout de maniere atomique.
     */
    @Override
    public ReservationResponse create(CreateReservationRequest request) {
        ParkingUser user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + request.getUserId()));
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + request.getVehicleId()));

        if (!request.getDateHeureDepartPrevue().isAfter(request.getDateHeureArriveePrevue())) {
            throw new BusinessException("La date de depart doit etre posterieure a la date d'arrivee");
        }

        boolean abonnementActif = hasActiveSubscription(vehicle.getId(), request.getDateHeureArriveePrevue().toLocalDate());

        List<SpaceType> preferences = SpaceAllocationPolicy.preferredTypes(user.getCategorie(), abonnementActif);
        ParkingSpace space = null;
        for (SpaceType type : preferences) {
            List<ParkingSpace> candidates = spaceRepository.findByStatutAndType(SpaceStatus.LIBRE, type);
            if (!candidates.isEmpty()) {
                space = candidates.get(0);
                break;
            }
        }
        if (space == null) {
            throw new BusinessException("Aucune place disponible pour attribuer cette reservation");
        }

        // Verification defensive : aucune reservation active ne doit deja
        // chevaucher ce creneau sur la place retenue.
        List<Reservation> conflits = reservationRepository.findOverlapping(
                space.getId(), request.getDateHeureArriveePrevue(), request.getDateHeureDepartPrevue(),
                List.of(ReservationStatus.CONFIRMEE, ReservationStatus.EN_COURS));
        if (!conflits.isEmpty()) {
            throw new ConflictException("Conflit detecte sur la place attribuee, veuillez reessayer");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setVehicle(vehicle);
        reservation.setSpace(space);
        reservation.setDateHeureArriveePrevue(request.getDateHeureArriveePrevue());
        reservation.setDateHeureDepartPrevue(request.getDateHeureDepartPrevue());
        reservation.setStatut(ReservationStatus.CONFIRMEE);
        Reservation saved = reservationRepository.save(reservation);

        space.setStatut(SpaceStatus.RESERVEE);
        spaceRepository.save(space);

        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getById(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationResponse> search(ReservationStatus statut, Long userId, Pageable pageable) {
        Specification<Reservation> spec = Specification.allOf(
                ReservationSpecifications.withStatut(statut),
                ReservationSpecifications.withUserId(userId));
        return reservationRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    public ReservationResponse cancel(Long id) {
        Reservation reservation = findOrThrow(id);
        if (reservation.getStatut() == ReservationStatus.TERMINEE || reservation.getStatut() == ReservationStatus.ANNULEE) {
            throw new InvalidOperationException("Cette reservation ne peut plus etre annulee (statut : " + reservation.getStatut() + ")");
        }
        if (reservation.getStatut() == ReservationStatus.EN_COURS) {
            throw new InvalidOperationException("Impossible d'annuler une reservation deja en cours (vehicule sur place)");
        }
        reservation.setStatut(ReservationStatus.ANNULEE);
        reservationRepository.save(reservation);

        ParkingSpace space = reservation.getSpace();
        if (space.getStatut() == SpaceStatus.RESERVEE) {
            space.setStatut(SpaceStatus.LIBRE);
            spaceRepository.save(space);
        }
        return mapper.toResponse(reservation);
    }

    private boolean hasActiveSubscription(Long vehicleId, LocalDate date) {
        return !subscriptionRepository
                .findByVehicleIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(vehicleId, date, date)
                .isEmpty();
    }

    private Reservation findOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable : " + id));
    }
}
