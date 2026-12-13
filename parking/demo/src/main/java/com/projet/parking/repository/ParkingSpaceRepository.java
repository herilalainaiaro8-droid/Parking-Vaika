package com.projet.parking.repository;

import com.projet.parking.entity.ParkingSpace;
import com.projet.parking.entity.SpaceStatus;
import com.projet.parking.entity.SpaceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface ParkingSpaceRepository extends JpaRepository<ParkingSpace, Long>, JpaSpecificationExecutor<ParkingSpace> {
    Optional<ParkingSpace> findByNumeroIgnoreCase(String numero);
    List<ParkingSpace> findByStatutAndType(SpaceStatus statut, SpaceType type);
    Page<ParkingSpace> findByStatut(SpaceStatus statut, Pageable pageable);
    long countByStatut(SpaceStatus statut);
    long countByType(SpaceType type);
}
