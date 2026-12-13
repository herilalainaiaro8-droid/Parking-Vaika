package com.projet.parking.repository;

import com.projet.parking.entity.ParkingSession;
import com.projet.parking.entity.SessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ParkingSessionRepository extends JpaRepository<ParkingSession, Long>, JpaSpecificationExecutor<ParkingSession> {
    Optional<ParkingSession> findFirstByVehicleIdAndStatut(Long vehicleId, SessionStatus statut);
    List<ParkingSession> findByStatut(SessionStatus statut);
    List<ParkingSession> findByDateHeureSortieBetween(LocalDateTime debut, LocalDateTime fin);

    /** Sessions facturees (terminees) sur une periode, paginees — page Facturation. */
    Page<ParkingSession> findByStatutAndDateHeureSortieBetween(
            SessionStatus statut, LocalDateTime debut, LocalDateTime fin, Pageable pageable);

    /** Sessions en cours, pour l'affichage "vehicules actuellement stationnes". */
    Page<ParkingSession> findByStatut(SessionStatus statut, Pageable pageable);
}
