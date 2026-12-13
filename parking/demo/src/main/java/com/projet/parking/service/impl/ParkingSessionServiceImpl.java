package com.projet.parking.service.impl;

import com.projet.parking.dto.request.EntryRequest;
import com.projet.parking.dto.request.ExitRequest;
import com.projet.parking.dto.response.RevenueResponse;
import com.projet.parking.dto.response.SessionResponse;
import com.projet.parking.entity.*;
import com.projet.parking.exception.BusinessException;
import com.projet.parking.exception.ConflictException;
import com.projet.parking.exception.InvalidOperationException;
import com.projet.parking.exception.ResourceNotFoundException;
import com.projet.parking.mapper.SessionMapper;
import com.projet.parking.repository.*;
import com.projet.parking.service.ParkingSessionService;
import com.projet.parking.util.SpaceAllocationPolicy;
import com.projet.parking.util.TarifCalculator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ParkingSessionServiceImpl implements ParkingSessionService {

    private final ParkingSessionRepository sessionRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSpaceRepository spaceRepository;
    private final ReservationRepository reservationRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final TarifConfigRepository tarifConfigRepository;
    private final SessionMapper mapper;

    public ParkingSessionServiceImpl(ParkingSessionRepository sessionRepository, VehicleRepository vehicleRepository,
                                      ParkingSpaceRepository spaceRepository, ReservationRepository reservationRepository,
                                      SubscriptionRepository subscriptionRepository, TarifConfigRepository tarifConfigRepository,
                                      SessionMapper mapper) {
        this.sessionRepository = sessionRepository;
        this.vehicleRepository = vehicleRepository;
        this.spaceRepository = spaceRepository;
        this.reservationRepository = reservationRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.tarifConfigRepository = tarifConfigRepository;
        this.mapper = mapper;
    }

    /**
     * Entree d'un vehicule dans le parking (operation transactionnelle,
     * point 7 du cahier des charges) : soit rattachement a une reservation
     * existante (place deja retenue), soit attribution automatique d'une
     * place libre compatible pour une entree directe (sans reservation).
     */
    @Override
    public SessionResponse enter(EntryRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + request.getVehicleId()));

        if (sessionRepository.findFirstByVehicleIdAndStatut(vehicle.getId(), SessionStatus.EN_COURS).isPresent()) {
            throw new ConflictException("Ce vehicule est deja enregistre comme stationne");
        }

        ParkingSpace space;
        Reservation reservation = null;

        if (request.getReservationId() != null) {
            reservation = reservationRepository.findById(request.getReservationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable : " + request.getReservationId()));
            if (!reservation.getVehicle().getId().equals(vehicle.getId())) {
                throw new BusinessException("Cette reservation ne correspond pas au vehicule indique");
            }
            if (reservation.getStatut() != ReservationStatus.CONFIRMEE) {
                throw new InvalidOperationException("Cette reservation n'est plus valide (statut : " + reservation.getStatut() + ")");
            }
            space = reservation.getSpace();
            reservation.setStatut(ReservationStatus.EN_COURS);
            reservationRepository.save(reservation);
        } else {
            ParkingUser user = vehicle.getProprietaire();
            boolean abonnementActif = hasActiveSubscription(vehicle.getId(), LocalDate.now());
            List<SpaceType> preferences = SpaceAllocationPolicy.preferredTypes(user.getCategorie(), abonnementActif);
            space = preferences.stream()
                    .flatMap(type -> spaceRepository.findByStatutAndType(SpaceStatus.LIBRE, type).stream())
                    .findFirst()
                    .orElseThrow(() -> new BusinessException("Aucune place disponible pour une entree directe"));
        }

        space.setStatut(SpaceStatus.OCCUPEE);
        spaceRepository.save(space);

        ParkingSession session = new ParkingSession();
        session.setVehicle(vehicle);
        session.setSpace(space);
        session.setReservation(reservation);
        session.setDateHeureEntree(LocalDateTime.now());
        session.setStatut(SessionStatus.EN_COURS);
        return mapper.toResponse(sessionRepository.save(session));
    }

    /**
     * Sortie d'un vehicule (operation transactionnelle) : calcul du montant
     * a facturer (duree, majoration VIP, reduction abonne, depassement par
     * rapport a l'heure de depart prevue, forfait journalier), liberation
     * de la place et cloture de la reservation associee le cas echeant.
     */
    @Override
    public SessionResponse exit(ExitRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + request.getVehicleId()));

        ParkingSession session = sessionRepository.findFirstByVehicleIdAndStatut(vehicle.getId(), SessionStatus.EN_COURS)
                .orElseThrow(() -> new BusinessException("Aucune session en cours pour ce vehicule"));

        LocalDateTime maintenant = LocalDateTime.now();
        ParkingSpace space = session.getSpace();
        Reservation reservation = session.getReservation();
        boolean abonnementActif = hasActiveSubscription(vehicle.getId(), maintenant.toLocalDate());
        boolean placeVip = space.getType() == SpaceType.VIP;
        LocalDateTime departPrevu = reservation != null ? reservation.getDateHeureDepartPrevue() : null;

        TarifConfig config = tarifConfigRepository.findById(1L).orElseGet(() -> tarifConfigRepository.save(new TarifConfig()));
        double montant = TarifCalculator.calculer(config, session.getDateHeureEntree(), maintenant, departPrevu, placeVip, abonnementActif);

        session.setDateHeureSortie(maintenant);
        session.setMontant(montant);
        session.setStatut(SessionStatus.TERMINEE);
        sessionRepository.save(session);

        space.setStatut(SpaceStatus.LIBRE);
        spaceRepository.save(space);

        if (reservation != null) {
            reservation.setStatut(ReservationStatus.TERMINEE);
            reservationRepository.save(reservation);
        }

        return mapper.toResponse(session);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionResponse getById(Long id) {
        return mapper.toResponse(sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session introuvable : " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SessionResponse> search(Pageable pageable) {
        return sessionRepository.findAll(pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SessionResponse> searchBilling(LocalDate from, LocalDate to, Pageable pageable) {
        LocalDateTime debut = (from != null ? from : LocalDate.now().minusDays(30)).atStartOfDay();
        LocalDateTime fin = (to != null ? to : LocalDate.now()).atTime(23, 59, 59);
        return sessionRepository
                .findByStatutAndDateHeureSortieBetween(SessionStatus.TERMINEE, debut, fin, pageable)
                .map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SessionResponse> searchActive(Pageable pageable) {
        return sessionRepository.findByStatut(SessionStatus.EN_COURS, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public RevenueResponse revenue(LocalDate from, LocalDate to) {
        LocalDateTime debut = (from != null ? from : LocalDate.now().minusDays(30)).atStartOfDay();
        LocalDateTime fin = (to != null ? to : LocalDate.now()).atTime(23, 59, 59);

        List<ParkingSession> sessions = sessionRepository.findByDateHeureSortieBetween(debut, fin);
        double total = sessions.stream().mapToDouble(s -> s.getMontant() != null ? s.getMontant() : 0.0).sum();

        RevenueResponse r = new RevenueResponse();
        r.setNombreSessions(sessions.size());
        r.setMontantTotal(Math.round(total * 100.0) / 100.0);
        r.setMontantMoyen(sessions.isEmpty() ? 0 : Math.round((total / sessions.size()) * 100.0) / 100.0);
        return r;
    }

    private boolean hasActiveSubscription(Long vehicleId, LocalDate date) {
        return !subscriptionRepository
                .findByVehicleIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(vehicleId, date, date)
                .isEmpty();
    }
}
