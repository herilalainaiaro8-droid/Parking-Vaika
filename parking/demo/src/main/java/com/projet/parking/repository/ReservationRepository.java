package com.projet.parking.repository;

import com.projet.parking.entity.Reservation;
import com.projet.parking.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {

    List<Reservation> findBySpaceIdAndStatutIn(Long spaceId, List<ReservationStatus> statuts);

    @Query("""
        select r from Reservation r
        where r.space.id = :spaceId
          and r.statut in :statuts
          and r.dateHeureArriveePrevue < :fin
          and r.dateHeureDepartPrevue > :debut
        """)
    List<Reservation> findOverlapping(@Param("spaceId") Long spaceId,
                                       @Param("debut") LocalDateTime debut,
                                       @Param("fin") LocalDateTime fin,
                                       @Param("statuts") List<ReservationStatus> statuts);
}
